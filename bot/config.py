import os
from dotenv import load_dotenv

load_dotenv()

BOT_TOKEN = os.getenv("BOT_TOKEN")
API_BASE_URL = os.getenv("API_BASE_URL", "http://localhost:8080/api")
MOCK_MODE = os.getenv("MOCK_MODE", "true").lower() == "true"
PROXY_URL = os.getenv("PROXY_URL")  # socks5://user:pass@host:port, пусто пока нет VPS

VENUE_TYPES = {"1": "internal", "2": "external"}

_raw_ids = os.getenv("DEVREL_TELEGRAM_IDS", "")
DEVREL_TELEGRAM_IDS = {int(x.strip()) for x in _raw_ids.split(",") if x.strip()}