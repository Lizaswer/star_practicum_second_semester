import os
from dotenv import load_dotenv

load_dotenv()

API_BASE_URL = os.getenv("API_BASE_URL", "http://localhost:8080/api")
MOCK_MODE = os.getenv("MOCK_MODE", "true").lower() == "true"
PROXY_URL = os.getenv("PROXY_URL")

YOUTUBE_API_KEY = os.getenv("YOUTUBE_API_KEY", "") # понадобится для YouTube/TG, не для Habr