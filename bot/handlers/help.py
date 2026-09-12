from aiogram import Router, F
from aiogram.filters import Command
from aiogram.types import Message, CallbackQuery, BotCommand, BotCommandScopeChat

from i18n import t, detect_lang
from user_prefs import set_lang_override

router = Router()

COMMANDS_RU = [
    BotCommand(command="report", description="Рассказать о выступлении"),
    BotCommand(command="verify", description="Очередь верификации (DevRel)"),
    BotCommand(command="language", description="Сменить язык / Change language"),
    BotCommand(command="cancel", description="Отменить текущий диалог"),
    BotCommand(command="help", description="Список команд и помощь"),
]

COMMANDS_EN = [
    BotCommand(command="report", description="Tell about a talk"),
    BotCommand(command="verify", description="Verification queue (DevRel)"),
    BotCommand(command="language", description="Change language / Сменить язык"),
    BotCommand(command="cancel", description="Cancel current dialog"),
    BotCommand(command="help", description="List of commands and help"),
]


async def set_commands_for_chat(bot, chat_id: int, lang: str):
    commands = COMMANDS_EN if lang == "en" else COMMANDS_RU
    await bot.set_my_commands(commands, scope=BotCommandScopeChat(chat_id=chat_id))


@router.message(Command("help"))
async def show_help(message: Message):
    lang = detect_lang(message.from_user)
    await message.answer(t("start_greeting", lang) + t("help_text", lang))


@router.message(Command("language"))
async def choose_language(message: Message):
    from aiogram.utils.keyboard import InlineKeyboardBuilder
    kb = InlineKeyboardBuilder()
    kb.button(text="Русский", callback_data="setlang_ru")
    kb.button(text="English", callback_data="setlang_en")
    kb.adjust(2)
    await message.answer("Choose language / Выберите язык:", reply_markup=kb.as_markup())


@router.callback_query(F.data.startswith("setlang_"))
async def set_language(callback: CallbackQuery):
    lang = callback.data.removeprefix("setlang_")
    set_lang_override(callback.from_user.id, lang)

    # обновляем меню команд именно для этого чата
    await set_commands_for_chat(callback.bot, callback.message.chat.id, lang)

    text = "Language set to English ✅" if lang == "en" else "Язык переключён на русский ✅"
    await callback.message.edit_text(text)
    await callback.answer()