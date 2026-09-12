import asyncio
import logging

from apscheduler.schedulers.asyncio import AsyncIOScheduler
from apscheduler.triggers.cron import CronTrigger

from sources.habr import fetch_habr_mentions
from sources.youtube import fetch_youtube_mentions
from sources.conf_site import fetch_conf_site_mentions
from sources.jugru import fetch_jugru_mentions
from dedup import deduplicate_matches
from api_client import api_client, ParsedPerformance

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("scheduler")


async def run_parser_cycle():
    logger.info("Запуск цикла парсинга")

    speakers = await api_client.get_known_speakers()
    logger.info(f"Известных спикеров для поиска: {len(speakers)}")

    habr_matches = await fetch_habr_mentions(speakers)
    logger.info(f"Habr: найдено совпадений — {len(habr_matches)}")

    youtube_matches = await fetch_youtube_mentions(speakers)
    logger.info(f"YouTube: найдено совпадений — {len(youtube_matches)}")

    conf_matches = await fetch_conf_site_mentions(speakers)
    logger.info(f"Ontico (HighLoad++/TeamLead): найдено совпадений — {len(conf_matches)}")

    jugru_matches = await fetch_jugru_mentions(speakers)
    logger.info(f"JUG Ru Group (HolyJS/SmartData): найдено совпадений — {len(jugru_matches)}")

    all_matches = habr_matches + youtube_matches + conf_matches + jugru_matches
    logger.info(f"Всего найдено до дедупликации: {len(all_matches)}")

    deduped = deduplicate_matches(all_matches)
    logger.info(f"После дедупликации: {len(deduped)}")

    for match in deduped:
        payload = ParsedPerformance(
            full_name_hint=match["full_name_hint"],
            title=match["title"],
            event_date=match["event_date"],
            source_url=match["source_url"],
        )
        result = await api_client.submit_parsed_performance(payload)
        extra = f" (+ ещё {len(match['also_found_at'])} источник(а))" if match["also_found_at"] else ""
        logger.info(f"  → {match['full_name_hint']}: {match['title'][:60]}...{extra} (id: {result['id']})")

    logger.info("Цикл парсинга завершён")


def start_scheduler():
    scheduler = AsyncIOScheduler(timezone="Europe/Moscow")
    scheduler.add_job(
        run_parser_cycle,
        trigger=CronTrigger(hour=3, minute=0),
        id="daily_parser",
    )
    scheduler.start()
    logger.info("Планировщик запущен — цикл ежедневно в 03:00 МСК")
    return scheduler


async def main():
    start_scheduler()
    while True:
        await asyncio.sleep(3600)


if __name__ == "__main__":
    asyncio.run(main())