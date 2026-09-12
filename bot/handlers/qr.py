from aiogram import Router, F
from aiogram.filters import CommandStart, CommandObject
from aiogram.fsm.context import FSMContext
from aiogram.types import Message
from aiogram.utils.keyboard import InlineKeyboardBuilder

from states import NpsForm
from api_client import api_client, NpsCreate
from i18n import t, detect_lang

router = Router()


@router.message(CommandStart(deep_link=True))
async def qr_start(message: Message, command: CommandObject, state: FSMContext):
    qr_token = command.args
    await state.update_data(qr_token=qr_token)

    kb = InlineKeyboardBuilder()
    kb.button(text="Русский", callback_data="lang_ru")
    kb.button(text="English", callback_data="lang_en")
    kb.adjust(2)
    await message.answer(t("qr_choose_lang"), reply_markup=kb.as_markup())

@router.callback_query(F.data.in_(["lang_ru", "lang_en"]))
async def qr_lang_chosen(callback, state: FSMContext):
    lang = "ru" if callback.data == "lang_ru" else "en"
    data = await state.get_data()
    qr_token = data.get("qr_token")

    performance = await api_client.get_performance_by_qr_token(qr_token)
    if performance is None:
        await callback.message.edit_text(t("qr_not_found", lang))
        await callback.answer()
        return

    await state.update_data(lang=lang, event_title=performance["title"])
    await state.set_state(NpsForm.score)
    await callback.message.edit_text(t("qr_ask_score", lang, event=performance["title"]))
    await callback.answer()


@router.message(NpsForm.score)
async def get_nps_score(message: Message, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    text = message.text.strip()
    if not text.isdigit() or not (0 <= int(text) <= 10):
        await message.answer(t("qr_score_invalid", lang))
        return
    await state.update_data(score=int(text))
    await state.set_state(NpsForm.comment)
    await message.answer(t("qr_ask_comment", lang))


@router.message(NpsForm.comment)
async def get_nps_comment(message: Message, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    comment = None if message.text.strip() == "-" else message.text.strip()

    payload = NpsCreate(
        qr_token=data["qr_token"],
        score=data["score"],
        comment=comment,
    )
    try:
        await api_client.submit_nps(payload)
        await message.answer(t("qr_thanks", lang))
    except Exception as e:
        await message.answer(t("qr_error", lang, error=type(e).__name__))
    finally:
        await state.clear()


@router.message(CommandStart())
async def plain_start(message: Message):
    lang = detect_lang(message.from_user)
    from i18n import TEXTS
    await message.answer(t("start_greeting", lang) + t("help_text", lang))