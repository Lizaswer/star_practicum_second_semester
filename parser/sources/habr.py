import feedparser
import httpx

HABR_RSS_URL = "https://habr.com/ru/rss/articles/"


async def fetch_habr_mentions(speaker_names: list[str]) -> list[dict]:
    """
    Ищет упоминания известных спикеров в свежих статьях Habr.
    Возвращает список совпадений с указанием, чьё имя найдено и где.
    """
    async with httpx.AsyncClient(timeout=15.0, follow_redirects=True) as client:
        resp = await client.get(HABR_RSS_URL)
        resp.raise_for_status()

    feed = feedparser.parse(resp.text)
    matches = []

    for entry in feed.entries:
        title = entry.get("title", "")
        summary = entry.get("summary", "")
        combined_text = f"{title} {summary}".lower()

        for name in speaker_names:
            if name.lower() in combined_text:
                matches.append({
                    "full_name_hint": name,
                    "title": title,
                    "source_url": entry.get("link", ""),
                    "event_date": None,
                    "published": entry.get("published", ""),
                })

    return matches