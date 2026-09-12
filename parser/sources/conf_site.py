import re
from urllib.parse import urljoin

import httpx
from bs4 import BeautifulSoup

CONFERENCE_SOURCES = [
    {"name": "HighLoad++ 2026 (Москва)", "url": "https://highload.ru/moscow/2026/abstracts"},
    {"name": "TeamLead Conf 2026 (Санкт-Петербург)", "url": "https://teamleadconf.ru/spb/2026/abstracts"},
]

ABSTRACT_LINK_PATTERN = re.compile(r"/abstracts/\d+/?$")
AUTHOR_LINK_PATTERN = re.compile(r"/authors/\d+/?$")

HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                  "(KHTML, like Gecko) Chrome/124.0 Safari/537.36"
}


def _extract_speaker_name(a_tag) -> str | None:
    """
    Имя докладчика может быть текстом самой ссылки (одна вёрстка)
    ИЛИ в alt соседнего <img> (другая вёрстка, как на TeamLead Conf,
    где сама ссылка на автора пустая).
    """
    text = a_tag.get_text(strip=True)
    if text:
        return text

    img = a_tag.find_next_sibling("img")
    if img and img.get("alt"):
        return img["alt"].strip()

    return None


def _extract_talks(html: str, base_url: str) -> list[dict]:
    soup = BeautifulSoup(html, "html.parser")
    talks = []

    current_title = None
    current_talk_url = None

    for a in soup.find_all("a", href=True):
        href = a["href"]

        if ABSTRACT_LINK_PATTERN.search(href):
            title_text = a.get_text(strip=True)
            if title_text:
                current_title = title_text
                current_talk_url = urljoin(base_url, href)

        elif AUTHOR_LINK_PATTERN.search(href) and current_title:
            name = _extract_speaker_name(a)
            if name:
                talks.append({
                    "speaker_name": name,
                    "title": current_title,
                    "source_url": current_talk_url,
                })

    return talks


async def fetch_conf_site_mentions(speaker_names: list[str]) -> list[dict]:
    matches = []

    async with httpx.AsyncClient(timeout=15.0, follow_redirects=True, headers=HEADERS) as client:
        for source in CONFERENCE_SOURCES:
            try:
                resp = await client.get(source["url"])
                resp.raise_for_status()
            except Exception as e:
                print(f"  ⚠ Не удалось загрузить {source['name']}: {type(e).__name__}")
                continue

            talks = _extract_talks(resp.text, source["url"])
            print(f"  {source['name']}: найдено докладов на странице — {len(talks)}")

            for talk in talks:
                for name in speaker_names:
                    if name.lower() == talk["speaker_name"].lower():
                        matches.append({
                            "full_name_hint": talk["speaker_name"],
                            "title": talk["title"],
                            "source_url": talk["source_url"],
                            "event_date": None,
                        })

    return matches