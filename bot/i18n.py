from user_prefs import get_lang_override

TEXTS = {
    "ru": {
        # --- общее ---
        "start_greeting": "Привет! Я бот StarLift — учёт спикерских выступлений.\n\n",
                "help_text": (
            "Доступные команды:\n\n"
            "/report — рассказать о выступлении\n"
            "  → сначала спрошу: вы сами выступали, или расскажете за коллегу\n\n"
            "/verify — очередь на верификацию (только для DevRel)\n\n"
            "/language — сменить язык интерфейса (русский / английский)\n\n"
            "/cancel — отменить текущий диалог в любой момент\n\n"
            "/help — показать это сообщение снова\n\n"
            "Отдельно: если вы были зрителем на выступлении и отсканировали "
            "QR-код в конце презентации — просто следуйте подсказкам, отдельная "
            "команда не нужна, форма оценки откроется автоматически."
        ),
        "cancel_nothing": "Нечего отменять.",
        "cancel_done": "Отменено. Начать заново: /report",

        # --- /report ---
        "report_intro": "Заведём запись о выступлении. В любой момент можно отменить: /cancel\n\nКто выступал?",
        "report_btn_self": "Я сам выступал",
        "report_btn_colleague": "Расскажу за коллегу",
        "report_self_confirm": "Записываю как: {name}",
        "report_self_note": "Если имя неверное — можно поправить на этапе проверки позже.\n\nШаг 2/6. Название мероприятия:",
        "report_colleague_note": "Расскажете за коллегу",
        "report_step1_name": "Шаг 1/6. ФИО спикера:",
        "report_name_invalid": "Похоже на неполное ФИО. Введите имя и фамилию полностью:",
        "report_step2_event": "Шаг 2/6. Название мероприятия:",
        "report_step3_date": "Шаг 3/6. Дата мероприятия (в формате ДД.ММ.ГГГГ):",
        "report_date_invalid": "Не получилось разобрать дату. Формат: ДД.ММ.ГГГГ, например 15.03.2026",
        "report_date_future": "Дата в будущем. Если выступление ещё не состоялось, заведите запись после того, как оно пройдёт. Введите дату ещё раз:",
        "report_date_too_old": "Дата слишком давняя (раньше {earliest}). Проверьте ввод и попробуйте снова:",
        "report_step4_city": "Шаг 4/6. Город проведения:",
        "report_step5_venue": "Шаг 5/6. Тип площадки:",
        "report_venue_internal": "Внутреннее (Сбер)",
        "report_venue_external": "Внешнее",
        "report_venue_selected": "Площадка: {venue}",
        "report_venue_internal_label": "внутренняя",
        "report_venue_external_label": "внешняя",
        "report_step6_url": "Шаг 6/6. Ссылка на запись/анонс (если нет — отправьте «-»):",
        "report_summary_title": "Проверьте данные:\n\n",
        "report_summary_speaker": "Спикер: {name}\n",
        "report_summary_event": "Мероприятие: {event}\n",
        "report_summary_date": "Дата: {date}\n",
        "report_summary_city": "Город: {city}\n",
        "report_summary_venue": "Площадка: {venue}\n",
        "report_summary_url": "Ссылка: {url}\n",
        "report_no_url": "нет",
        "report_btn_confirm": "✅ Отправить",
        "report_btn_restart": "✏️ Начать заново",
        "report_restart": "Начнём заново. /report",
        "report_success": "Готово! Запись сохранена (id: {id}, статус: {status}).",
        "report_error": "Не получилось сохранить запись. Попробуйте позже.\n(тех. детали: {error})",

        # --- QR / NPS ---
        "qr_choose_lang": "Choose your language / Выберите язык:",
        "qr_not_found": "Не нашли мероприятие по этой ссылке. Возможно, QR-код устарел — обратитесь к организатору.",
        "qr_ask_score": "Оцените выступление на «{event}»\n\nНасколько вероятно, что вы порекомендуете этого спикера коллегам? Оценка от 0 до 10:",
        "qr_score_invalid": "Введите число от 0 до 10:",
        "qr_ask_comment": "Комментарий (необязательно, если нет — отправьте «-»):",
        "qr_thanks": "Спасибо за оценку! Она сохранена анонимно.",
        "qr_error": "Не получилось сохранить оценку. Попробуйте позже.\n(тех. детали: {error})",

        # --- /verify ---
        "verify_no_access": "Эта команда доступна только DevRel. Если это ошибка — обратитесь к администратору системы.",
        "verify_empty": "Очередь верификации пуста.",
        "verify_all_done": "Очередь верификации пуста. Все записи обработаны.",
        "verify_item_header": "Запись {current} из {total}\n\n",
        "verify_speaker": "Спикер: {name}\n",
        "verify_event": "Мероприятие: {event}\n",
        "verify_date": "Дата: {date}\n",
        "verify_city": "Город: {city}\n",
        "verify_venue": "Площадка: {venue}\n",
        "verify_source": "Источник: {source}",
        "verify_match_score": "\nСовпадение со спикером в базе: {score}%",
        "verify_multiple_candidates": "\n\n⚠ Найдено несколько похожих спикеров ({count}). Выберите нужного кнопкой ниже:",
        "verify_candidate_option": "{name} ({score}%)",
        "verify_btn_confirm": "✅ Подтвердить",
        "verify_btn_reject": "❌ Отклонить",
        "verify_btn_skip": "⏭ Пропустить",
        "verify_btn_web": "🌐 Редактировать в StarLift",
        "verify_confirmed": "✅ Подтверждено: {name} — {event}",
        "verify_rejected": "❌ Отклонено: {name} — {event}",
        "verify_skipped": "⏭ Пропущено, вернётесь к ней при следующем /verify",
        "verify_no_rights": "Недостаточно прав",
        "verify_web_hint": "Откройте запись #{id} в веб-версии StarLift для редактирования",
    },
    "en": {
        "start_greeting": "Hi! I'm the StarLift bot — speaker activity tracking.\n\n",
                "help_text": (
            "Available commands:\n\n"
            "/report — tell about a talk\n"
            "  → I'll first ask: did you speak yourself, or are you reporting a colleague\n\n"
            "/verify — verification queue (DevRel only)\n\n"
            "/language — change interface language (Russian / English)\n\n"
            "/cancel — cancel the current dialog at any time\n\n"
            "/help — show this message again\n\n"
            "Separately: if you were in the audience and scanned a QR code "
            "at the end of a talk — just follow the prompts, no extra command needed, "
            "the rating form will open automatically."
        ),
        "cancel_nothing": "Nothing to cancel.",
        "cancel_done": "Cancelled. Start again: /report",

        "report_intro": "Let's log a talk. You can cancel anytime: /cancel\n\nWho spoke?",
        "report_btn_self": "I spoke myself",
        "report_btn_colleague": "Reporting a colleague",
        "report_self_confirm": "Logging as: {name}",
        "report_self_note": "If the name is wrong, it can be fixed during verification later.\n\nStep 2/6. Event name:",
        "report_colleague_note": "Reporting a colleague",
        "report_step1_name": "Step 1/6. Speaker's full name:",
        "report_name_invalid": "That doesn't look like a full name. Please enter first and last name:",
        "report_step2_event": "Step 2/6. Event name:",
        "report_step3_date": "Step 3/6. Event date (format DD.MM.YYYY):",
        "report_date_invalid": "Couldn't parse the date. Format: DD.MM.YYYY, e.g. 15.03.2026",
        "report_date_future": "That date is in the future. If the talk hasn't happened yet, log it afterwards. Enter the date again:",
        "report_date_too_old": "That date is too old (before {earliest}). Please check and try again:",
        "report_step4_city": "Step 4/6. City:",
        "report_step5_venue": "Step 5/6. Venue type:",
        "report_venue_internal": "Internal (Sber)",
        "report_venue_external": "External",
        "report_venue_selected": "Venue: {venue}",
        "report_venue_internal_label": "internal",
        "report_venue_external_label": "external",
        "report_step6_url": "Step 6/6. Link to recording/announcement (send «-» if none):",
        "report_summary_title": "Please check the details:\n\n",
        "report_summary_speaker": "Speaker: {name}\n",
        "report_summary_event": "Event: {event}\n",
        "report_summary_date": "Date: {date}\n",
        "report_summary_city": "City: {city}\n",
        "report_summary_venue": "Venue: {venue}\n",
        "report_summary_url": "Link: {url}\n",
        "report_no_url": "none",
        "report_btn_confirm": "✅ Submit",
        "report_btn_restart": "✏️ Start over",
        "report_restart": "Let's start over. /report",
        "report_success": "Done! Record saved (id: {id}, status: {status}).",
        "report_error": "Couldn't save the record. Please try again later.\n(details: {error})",

        "qr_choose_lang": "Choose your language / Выберите язык:",
        "qr_not_found": "Couldn't find this event. The QR code may be outdated — please check with the organizer.",
        "qr_ask_score": "Rate the talk «{event}»\n\nHow likely are you to recommend this speaker to colleagues? Score 0–10:",
        "qr_score_invalid": "Please enter a number from 0 to 10:",
        "qr_ask_comment": "Comment (optional, send «-» if none):",
        "qr_thanks": "Thanks for the rating! It's saved anonymously.",
        "qr_error": "Couldn't save the rating. Please try again later.\n(details: {error})",

        "verify_no_access": "This command is available to DevRel only. If this is a mistake, contact your system administrator.",
        "verify_empty": "Verification queue is empty.",
        "verify_all_done": "Verification queue is empty. All records processed.",
        "verify_item_header": "Record {current} of {total}\n\n",
        "verify_speaker": "Speaker: {name}\n",
        "verify_event": "Event: {event}\n",
        "verify_date": "Date: {date}\n",
        "verify_city": "City: {city}\n",
        "verify_venue": "Venue: {venue}\n",
        "verify_source": "Source: {source}",
        "verify_match_score": "\nMatch with a known speaker: {score}%",
        "verify_multiple_candidates": "\n\n⚠ Several similar speakers found ({count}). Pick the right one below:",
        "verify_candidate_option": "{name} ({score}%)", 
        "verify_btn_confirm": "✅ Confirm",
        "verify_btn_reject": "❌ Reject",
        "verify_btn_skip": "⏭ Skip",
        "verify_btn_web": "🌐 Edit in StarLift",
        "verify_confirmed": "✅ Confirmed: {name} — {event}",
        "verify_rejected": "❌ Rejected: {name} — {event}",
        "verify_skipped": "⏭ Skipped, you'll see it again on the next /verify",
        "verify_no_rights": "Insufficient permissions",
        "verify_web_hint": "Open record #{id} in the StarLift web app to edit",
    },
}

def detect_lang(telegram_user) -> str:
    """
    Приоритет:
    1. Ручной выбор пользователя (/language), если был сделан
    2. Автоопределение по language_code из Telegram
    3. Русский по умолчанию
    """
    override = get_lang_override(telegram_user.id)
    if override:
        return override

    code = getattr(telegram_user, "language_code", None) or "ru"
    return "en" if code.lower().startswith("en") else "ru"


def t(key: str, lang: str = "ru", **kwargs) -> str:
    lang = lang if lang in TEXTS else "ru"
    template = TEXTS[lang].get(key) or TEXTS["ru"].get(key, key)
    return template.format(**kwargs) if kwargs else template