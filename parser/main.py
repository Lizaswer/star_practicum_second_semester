import asyncio

from sources.habr import fetch_habr_mentions
from sources.youtube import fetch_youtube_mentions
from sources.conf_site import fetch_conf_site_mentions
from sources.jugru import fetch_jugru_mentions
from dedup import deduplicate_matches
from api_client import api_client, ParsedPerformance


async def run_habr_check():
    speakers = await api_client.get_known_speakers()
    print(f"Ищем упоминания {len(speakers)} спикеров: {speakers}")

    habr_matches = await fetch_habr_mentions(speakers)
    print(f"Habr: найдено совпадений — {len(habr_matches)}")

    youtube_matches = await fetch_youtube_mentions(speakers)
    print(f"YouTube: найдено совпадений — {len(youtube_matches)}")

    conf_matches = await fetch_conf_site_mentions(speakers)
    print(f"Ontico (HighLoad++/TeamLead): найдено совпадений — {len(conf_matches)}")

    jugru_matches = await fetch_jugru_mentions(speakers)
    print(f"JUG Ru Group (HolyJS/SmartData): найдено совпадений — {len(jugru_matches)}")

    all_matches = habr_matches + youtube_matches + conf_matches + jugru_matches
    print(f"\nВсего найдено до дедупликации: {len(all_matches)}")

    deduped = deduplicate_matches(all_matches)
    print(f"После дедупликации: {len(deduped)}\n")

    for match in deduped:
        payload = ParsedPerformance(
            full_name_hint=match["full_name_hint"],
            title=match["title"],
            event_date=match["event_date"],
            source_url=match["source_url"],
        )
        result = await api_client.submit_parsed_performance(payload)
        extra = f" (+ ещё {len(match['also_found_at'])} источник(а))" if match["also_found_at"] else ""
        print(f"  → {match['full_name_hint']}: {match['title'][:60]}...{extra} (id: {result['id']})")


if __name__ == "__main__":
    asyncio.run(run_habr_check())