from aiogram import Router, F
from aiogram.filters import Command
from aiogram.fsm.context import FSMContext
from aiogram.types import Message, CallbackQuery
from aiogram.utils.keyboard import InlineKeyboardBuilder

from states import VerifyForm
from api_client import api_client
from config import DEVREL_TELEGRAM_IDS
from i18n import t, detect_lang

router = Router()


def format_item(item: dict, lang: str) -> str:
    venue_label = t("report_venue_internal_label", lang) if item["venue_type"] == "internal" else t("report_venue_external_label", lang)
    text = (
        t("verify_speaker", lang, name=item["full_name"])
        + t("verify_event", lang, event=item["title"])
        + t("verify_date", lang, date=item["event_date"])
        + t("verify_city", lang, city=item["city"])
        + t("verify_venue", lang, venue=venue_label)
        + t("verify_source", lang, source=item["source"])
    )
    candidates = item.get("candidates") or []
    if len(candidates) > 1:
        # Неоднозначное совпадение — не показываем "средний" score, просим
        # выбрать конкретного кандидата явно (см. docs/FRONTEND.md backend'а:
        # "Не следует автоматически выбирать первый элемент candidates").
        text += t("verify_multiple_candidates", lang, count=len(candidates))
    elif item.get("match_score") is not None:
        text += t("verify_match_score", lang, score=int(item["match_score"] * 100))
    return text


def review_keyboard(item: dict, lang: str):
    kb = InlineKeyboardBuilder()
    candidates = item.get("candidates") or []
    row_sizes = []

    if len(candidates) > 1:
        # Неоднозначно — DevRel обязан выбрать конкретного кандидата,
        # автоматический выбор первого не допускается.
        for c in candidates:
            label = t("verify_candidate_option", lang, name=c["full_name"], score=int(c["score"] * 100))
            kb.button(text=label, callback_data=f"verify_pick_{c['id']}")
            row_sizes.append(1)
    else:
        # 0 или 1 кандидат: backend сам разрешит однозначно (по known speaker_id
        # или единственному точному совпадению ФИО) — match_candidate_id не нужен.
        kb.button(text=t("verify_btn_confirm", lang), callback_data="verify_confirm")
        row_sizes.append(1)

    kb.button(text=t("verify_btn_reject", lang), callback_data="verify_reject")
    kb.button(text=t("verify_btn_skip", lang), callback_data="verify_skip")
    row_sizes.append(2)
    kb.button(text=t("verify_btn_web", lang), callback_data="verify_web")
    row_sizes.append(1)

    kb.adjust(*row_sizes)
    return kb.as_markup()


async def show_current_item(message: Message, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    queue = data.get("queue", [])
    index = data.get("index", 0)

    if index >= len(queue):
        await state.clear()
        await message.answer(t("verify_all_done", lang))
        return

    item = queue[index]
    await state.set_state(VerifyForm.reviewing)
    header = t("verify_item_header", lang, current=index + 1, total=len(queue))
    await message.answer(header + format_item(item, lang), reply_markup=review_keyboard(item, lang))


def _check_access(user_id: int) -> bool:
    return user_id in DEVREL_TELEGRAM_IDS


async def _advance_after_decision(callback: CallbackQuery, state: FSMContext, data: dict):
    await state.update_data(index=data["index"] + 1)
    await show_current_item(callback.message, state)
    await callback.answer()


@router.message(Command("verify"))
async def start_verify(message: Message, state: FSMContext):
    lang = detect_lang(message.from_user)
    if not _check_access(message.from_user.id):
        await message.answer(t("verify_no_access", lang))
        return

    await state.clear()
    await state.update_data(lang=lang)
    queue = await api_client.get_verification_queue()
    if not queue:
        await message.answer(t("verify_empty", lang))
        return
    await state.update_data(queue=queue, index=0)
    await show_current_item(message, state)


@router.callback_query(VerifyForm.reviewing, F.data == "verify_confirm")
async def confirm_item(callback: CallbackQuery, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    if not _check_access(callback.from_user.id):
        await callback.answer(t("verify_no_rights", lang), show_alert=True)
        return
    item = data["queue"][data["index"]]
    # 0 или 1 кандидат — можно подтверждать без явного match_candidate_id,
    # backend сам разрешит по known speaker_id или единственному точному совпадению.
    await api_client.confirm_performance(item["id"])
    await callback.message.edit_text(t("verify_confirmed", lang, name=item["full_name"], event=item["title"]))
    await _advance_after_decision(callback, state, data)


@router.callback_query(VerifyForm.reviewing, F.data.startswith("verify_pick_"))
async def pick_candidate(callback: CallbackQuery, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    if not _check_access(callback.from_user.id):
        await callback.answer(t("verify_no_rights", lang), show_alert=True)
        return
    item = data["queue"][data["index"]]
    match_candidate_id = int(callback.data.removeprefix("verify_pick_"))
    await api_client.confirm_performance(item["id"], match_candidate_id)
    await callback.message.edit_text(t("verify_confirmed", lang, name=item["full_name"], event=item["title"]))
    await _advance_after_decision(callback, state, data)


@router.callback_query(VerifyForm.reviewing, F.data == "verify_reject")
async def reject_item(callback: CallbackQuery, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    if not _check_access(callback.from_user.id):
        await callback.answer(t("verify_no_rights", lang), show_alert=True)
        return
    item = data["queue"][data["index"]]
    await api_client.reject_performance(item["id"])
    await callback.message.edit_text(t("verify_rejected", lang, name=item["full_name"], event=item["title"]))
    await _advance_after_decision(callback, state, data)


@router.callback_query(VerifyForm.reviewing, F.data == "verify_skip")
async def skip_item(callback: CallbackQuery, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    if not _check_access(callback.from_user.id):
        await callback.answer(t("verify_no_rights", lang), show_alert=True)
        return
    await callback.message.edit_text(t("verify_skipped", lang))
    await _advance_after_decision(callback, state, data)


@router.callback_query(VerifyForm.reviewing, F.data == "verify_web")
async def open_in_web(callback: CallbackQuery, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    item = data["queue"][data["index"]]
    await callback.answer(t("verify_web_hint", lang, id=item["id"]), show_alert=True)