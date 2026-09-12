"""
Утилита для генерации тестовых QR-кодов на время, пока backend
не выкатил реальный эндпоинт GET /api/events/{id}/qr (см. план, день 9).

Использование:
    python tools/generate_test_qr.py
    python tools/generate_test_qr.py --token my_event_42 --name "Моя конфа"

Когда backend будет готов — этот скрипт можно оставить как инструмент
для ручного дебага, реальные QR будут приходить с бэка.
"""

import argparse
import os
import sys

import qrcode

sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from config import BOT_TOKEN  # noqa: E402  — только чтобы упасть с понятной ошибкой, если .env не настроен


def get_bot_username() -> str:
    username = os.getenv("BOT_USERNAME")
    if not username:
        raise SystemExit(
            "Не задан BOT_USERNAME. Добавьте в .env строку:\n"
            "BOT_USERNAME=имя_вашего_бота_без_собаки"
        )
    return username


def generate_qr(qr_token: str, output_path: str) -> str:
    bot_username = get_bot_username()
    deep_link = f"https://t.me/{bot_username}?start={qr_token}"

    img = qrcode.make(deep_link)
    img.save(output_path)
    return deep_link


def main():
    parser = argparse.ArgumentParser(description="Генератор тестового QR для NPS-флоу")
    parser.add_argument("--token", default="test_token_123", help="qr_token мероприятия")
    parser.add_argument("--output", default="event_qr_test.png", help="Куда сохранить PNG")
    args = parser.parse_args()

    deep_link = generate_qr(args.token, args.output)
    print(f"QR сохранён: {args.output}")
    print(f"Ссылка внутри: {deep_link}")
    print(f"Токен: {args.token}")


if __name__ == "__main__":
    main()