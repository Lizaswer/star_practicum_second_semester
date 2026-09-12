from datetime import datetime, timedelta

from aiogram import Router, F
from aiogram.filters import Command
from aiogram.fsm.context import FSMContext
from aiogram.types import Message
from aiogram.utils.keyboard import InlineKeyboardBuilder

from states import ReportForm
from api_client import api_client, PerformanceCreate
from i18n import t, detect_lang

router = Router()


@router.message(Command("report"))
async def start_report(message: Message, state: FSMContext):
    lang = detect_lang(message.from_user)
    await state.clear()
    await state.update_data(lang=lang)
    await state.set_state(ReportForm.choose_type)

    kb = InlineKeyboardBuilder()
    kb.button(text=t("report_btn_self", lang), callback_data="self_report")
    kb.button(text=t("report_btn_colleague", lang), callback_data="colleague_report")
    kb.adjust(1)
    await message.answer(t("report_intro", lang), reply_markup=kb.as_markup())


@router.message(Command("cancel"))
async def cancel_report(message: Message, state: FSMContext):
    lang = detect_lang(message.from_user)
    current = await state.get_state()
    if current is None:
        await message.answer(t("cancel_nothing", lang))
        return
    await state.clear()
    await message.answer(t("cancel_done", lang))


@router.callback_query(ReportForm.choose_type, F.data.in_(["self_report", "colleague_report"]))
async def choose_report_type(callback, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    is_self = callback.data == "self_report"
    await state.update_data(reported_by_self=is_self)

    if is_self:
        suggested_name = callback.from_user.full_name
        await state.update_data(full_name=suggested_name)
        await state.set_state(ReportForm.event_name)
        await callback.message.edit_text(t("report_self_confirm", lang, name=suggested_name))
        await callback.message.answer(t("report_self_note", lang))
    else:
        await state.set_state(ReportForm.full_name)
        await callback.message.edit_text(t("report_colleague_note", lang))
        await callback.message.answer(t("report_step1_name", lang))
    await callback.answer()


@router.message(ReportForm.full_name)
async def get_full_name(message: Message, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    name = message.text.strip()
    if len(name) < 3 or " " not in name:
        await message.answer(t("report_name_invalid", lang))
        return
    await state.update_data(full_name=name)
    await state.set_state(ReportForm.event_name)
    await message.answer(t("report_step2_event", lang))


@router.message(ReportForm.event_name)
async def get_event_name(message: Message, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    await state.update_data(event_name=message.text.strip())
    await state.set_state(ReportForm.event_date)
    await message.answer(t("report_step3_date", lang))


@router.message(ReportForm.event_date)
async def get_event_date(message: Message, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    raw = message.text.strip()
    try:
        parsed = datetime.strptime(raw, "%d.%m.%Y")
    except ValueError:
        await message.answer(t("report_date_invalid", lang))
        return

    today = datetime.now()
    earliest_allowed = today - timedelta(days=365 * 3)

    if parsed > today:
        await message.answer(t("report_date_future", lang))
        return
    if parsed < earliest_allowed:
        await message.answer(t("report_date_too_old", lang, earliest=earliest_allowed.strftime("%d.%m.%Y")))
        return

    await state.update_data(event_date=parsed.strftime("%Y-%m-%d"))
    await state.set_state(ReportForm.city)
    await message.answer(t("report_step4_city", lang))


@router.message(ReportForm.city)
async def get_city(message: Message, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    await state.update_data(city=message.text.strip())
    await state.set_state(ReportForm.venue_type)

    kb = InlineKeyboardBuilder()
    kb.button(text=t("report_venue_internal", lang), callback_data="venue_internal")
    kb.button(text=t("report_venue_external", lang), callback_data="venue_external")
    kb.adjust(1)
    await message.answer(t("report_step5_venue", lang), reply_markup=kb.as_markup())


@router.callback_query(ReportForm.venue_type, F.data.startswith("venue_"))
async def get_venue_type(callback, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    venue_type = "internal" if callback.data == "venue_internal" else "external"
    venue_label = t("report_venue_internal_label", lang) if venue_type == "internal" else t("report_venue_external_label", lang)

    await state.update_data(venue_type=venue_type)
    await state.set_state(ReportForm.source_url)
    await callback.message.edit_text(t("report_venue_selected", lang, venue=venue_label))
    await callback.message.answer(t("report_step6_url", lang))
    await callback.answer()


@router.message(ReportForm.source_url)
async def get_source_url(message: Message, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    url = None if message.text.strip() == "-" else message.text.strip()
    await state.update_data(source_url=url)
    data = await state.get_data()
    await state.set_state(ReportForm.confirm)

    venue_label = t("report_venue_internal_label", lang) if data["venue_type"] == "internal" else t("report_venue_external_label", lang)
    summary = (
        t("report_summary_title", lang)
        + t("report_summary_speaker", lang, name=data["full_name"])
        + t("report_summary_event", lang, event=data["event_name"])
        + t("report_summary_date", lang, date=data["event_date"])
        + t("report_summary_city", lang, city=data["city"])
        + t("report_summary_venue", lang, venue=venue_label)
        + t("report_summary_url", lang, url=url or t("report_no_url", lang))
    )
    kb = InlineKeyboardBuilder()
    kb.button(text=t("report_btn_confirm", lang), callback_data="confirm_yes")
    kb.button(text=t("report_btn_restart", lang), callback_data="confirm_no")
    kb.adjust(1)
    await message.answer(summary, reply_markup=kb.as_markup())


@router.callback_query(ReportForm.confirm, F.data == "confirm_no")
async def restart(callback, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    await state.clear()
    await callback.message.edit_text(t("report_restart", lang))
    await callback.answer()

@router.callback_query(ReportForm.confirm, F.data == "confirm_yes")
async def submit_report(callback, state: FSMContext):
    data = await state.get_data()
    lang = data.get("lang", "ru")
    payload = PerformanceCreate(
        full_name=data["full_name"],
        title=data["event_name"],
        event_date=data["event_date"],
        city=data["city"],
        venue_type=data["venue_type"],
        source_url=data.get("source_url"),
        reported_by_self=data.get("reported_by_self", False),
    )
    try:
        result = await api_client.create_performance(payload)
        await callback.message.edit_text(t("report_success", lang, id=result["id"], status=result["status"]))
    except Exception as e:
        await callback.message.edit_text(t("report_error", lang, error=type(e).__name__))
    finally:
        await state.clear()
    await callback.answer()