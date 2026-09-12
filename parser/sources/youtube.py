import httpx

from config import YOUTUBE_API_KEY, PROXY_URL, MOCK_MODE

YOUTUBE_SEARCH_URL = "https://www.googleapis.com/youtube/v3/search"


def _build_query(speaker_name: str) -> str:
    """Ищем упоминания спикера в связке с компанией, чтобы снизить количество случайных совпадений."""
    return f'"{speaker_name}" Сбер'


async def _search_youtube(speaker_name: str) -> list[dict]:
    if not YOUTUBE_API_KEY:
        raise RuntimeError("YOUTUBE_API_KEY не задан в .env")

    params = {
        "part": "snippet",
        "q": _build_query(speaker_name),
        "type": "video",
        "maxResults": 5,
        "order": "date",  # сначала свежие — логика та же, что и с Habr: не архив, а окно
        "key": YOUTUBE_API_KEY,
    }

    proxy = PROXY_URL if PROXY_URL else None
    async with httpx.AsyncClient(timeout=15.0, proxy=proxy) as client:
        resp = await client.get(YOUTUBE_SEARCH_URL, params=params)
        resp.raise_for_status()
        return resp.json().get("items", [])


async def fetch_youtube_mentions(speaker_names: list[str]) -> list[dict]:
    """
    Ищет упоминания известных спикеров на YouTube.
    В MOCK_MODE возвращает фиксированные тестовые данные, не дергая реальный API.
    """
    if MOCK_MODE:
        print(f"[MOCK] YouTube search для {len(speaker_names)} спикеров")
        return [
            {
                "full_name_hint": speaker_names[0] if speaker_names else "Тест Тестов",
                "title": "Доклад с DevRel Conf 2026 — тестовое видео",
                "source_url": "https://www.youtube.com/watch?v=test123",
                "event_date": None,
            }
        ]

    matches = []
    for name in speaker_names:
        try:
            items = await _search_youtube(name)
        except Exception as e:
            print(f"  ⚠ Ошибка поиска по «{name}»: {type(e).__name__}: {e}")
            continue

        for item in items:
            snippet = item.get("snippet", {})
            video_id = item.get("id", {}).get("videoId")
            if not video_id:
                continue

            matches.append({
                "full_name_hint": name,
                "title": snippet.get("title", ""),
                "source_url": f"https://www.youtube.com/watch?v={video_id}",
                "event_date": snippet.get("publishedAt", "")[:10] or None,  # YYYY-MM-DD из ISO-даты
            })

    return matches