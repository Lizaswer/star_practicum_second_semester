import re
import httpx
from bs4 import BeautifulSoup

# JUG Ru Group — одна платформа на десятки конференций (HolyJS, SmartData,
# JPoint, Joker, DevOops, Mobius и др.). Структура одинаковая: страница
# /speakers/ со списком имя+компания, ссылки на профиль вида /persons/{uuid}/.
#
# ВАЖНО: у некоторых конференций текущий сезон уже "архивный" (например,
# HolyJS 2026 Spring прошёл, и живёт по адресу /archive/2026%20Spring/speakers/),
# у других — актуальный без archive-префикса (SmartData). Это нужно проверять
# и обновлять при смене сезона конференции — не вечная константа.
JUGRU_SOURCES = [
    {
        "name": "HolyJS 2026 Spring",
        "url": "https://holyjs.ru/archive/2026%20Spring/speakers/",
    },
    {
        "name": "SmartData 2026",
        "url": "https://smartdataconf.ru/speakers/",
    },
]

PERSON_LINK_PATTERN = re.compile(r"/persons/[0-9a-f]{32}/?$")


def _extract_speakers(html: str) -> list[dict]:
    """
    Извлекает пары (имя, компания) по ссылкам на профиль докладчика.
    На этой странице нет названия конкретного доклада — только ростер
    спикеров конференции, поэтому title будет обобщённым.
    """
    soup = BeautifulSoup(html, "html.parser")
    speakers = []

    for a in soup.find_all("a", href=True):
        if not PERSON_LINK_PATTERN.search(a["href"]):
            continue

        name = a.get_text(strip=True)
        if not name:
            continue

        # Компания обычно идёт следующей строкой текста в том же блоке —
        # берём родительский контейнер и достаём текст после имени.
        container = a.find_parent(["li", "div"])
        company = None
        if container:
            lines = [line.strip() for line in container.get_text("\n").split("\n") if line.strip()]
            if name in lines:
                idx = lines.index(name)
                if idx + 1 < len(lines):
                    company = lines[idx + 1]

        profile_url = a["href"] if a["href"].startswith("http") else f"https://{a['href'].lstrip('/')}"
        speakers.append({"name": name, "company": company, "profile_url": profile_url})

    return speakers


async def fetch_jugru_mentions(speaker_names: list[str]) -> list[dict]:
    matches = []

    async with httpx.AsyncClient(timeout=15.0, follow_redirects=True) as client:
        for source in JUGRU_SOURCES:
            try:
                resp = await client.get(source["url"])
                resp.raise_for_status()
            except Exception as e:
                print(f"  ⚠ Не удалось загрузить {source['name']}: {type(e).__name__}")
                continue

            speakers = _extract_speakers(resp.text)
            print(f"  {source['name']}: найдено спикеров на странице — {len(speakers)}")

            for speaker in speakers:
                for name in speaker_names:
                    if name.lower() == speaker["name"].lower():
                        matches.append({
                            "full_name_hint": speaker["name"],
                            "title": f"Спикер на {source['name']}" + (f" ({speaker['company']})" if speaker["company"] else ""),
                            "source_url": speaker["profile_url"],
                            "event_date": None,
                        })

    return matches