import asyncio
import logging

from aiogram import Bot, Dispatcher
from aiogram.client.session.aiohttp import AiohttpSession
from aiogram.fsm.storage.memory import MemoryStorage
from aiogram.types import BotCommand

from config import BOT_TOKEN, PROXY_URL
from handlers import report, qr, help as help_handler, verify

async def set_commands(bot: Bot):
    commands = [
        BotCommand(command="report", description="Рассказать о выступлении"),
        BotCommand(command="verify", description="Очередь верификации (DevRel)"),
        BotCommand(command="language", description="Сменить язык / Change language"),
        BotCommand(command="cancel", description="Отменить текущий диалог"),
        BotCommand(command="help", description="Список команд и помощь"),
    ]
    await bot.set_my_commands(commands)


async def main():
    logging.basicConfig(level=logging.INFO)

    # Telegram заблокирован в РФ — все запросы к Telegram API (не к нашему
    # backend, для этого есть отдельный PROXY_URL в api_client.py) должны идти
    # через SOCKS5-прокси на VPS вне РФ (см. ТЗ, критерий приёмки MVP).
    # aiogram сам разбирает socks5://user:pass@host:port через aiohttp_socks.
    session = AiohttpSession(proxy=PROXY_URL) if PROXY_URL else None
    if not PROXY_URL:
        logging.warning(
            "PROXY_URL не задан — бот подключается к Telegram напрямую. "
            "На сервере в РФ это не будет работать."
        )

    bot = Bot(token=BOT_TOKEN, session=session)
    dp = Dispatcher(storage=MemoryStorage())

    await set_commands(bot)

    dp.include_router(qr.router)
    dp.include_router(help_handler.router)
    dp.include_router(verify.router)
    dp.include_router(report.router)

    await bot.delete_webhook(drop_pending_updates=True)
    await dp.start_polling(bot)

if __name__ == "__main__":
    asyncio.run(main())