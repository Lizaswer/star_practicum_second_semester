import httpx
from dataclasses import dataclass, asdict

from config import API_BASE_URL, MOCK_MODE, PROXY_URL


@dataclass
class ParsedPerformance:
    full_name_hint: str    # ФИО, которое парсер извлёк из текста — ещё не привязано к speaker_id
    title: str
    event_date: str | None  # может быть неизвестна, если это просто статья/упоминание
    source_url: str
    source: str = "parser"


class ApiClient:
    def __init__(self):
        self.base_url = API_BASE_URL
        self.proxy = PROXY_URL if PROXY_URL else None

    async def submit_parsed_performance(self, data: ParsedPerformance) -> dict:
        if MOCK_MODE:
            print(f"[MOCK] POST /performances (parsed) -> {asdict(data)}")
            return {"id": 1, "status": "parsed_unverified"}
        async with httpx.AsyncClient(proxy=self.proxy) as client:
            resp = await client.post(f"{self.base_url}/performances", json=asdict(data))
            resp.raise_for_status()
            return resp.json()

    async def get_known_speakers(self) -> list[str]:
        """Список известных спикеров для поиска упоминаний. Пока — моки."""
        if MOCK_MODE:
            return ["Иван Петров", "Анна Смирнова", "Dmitry Starosta", "Юрий Карпов", "Александр Непочатых"]
        async with httpx.AsyncClient(proxy=self.proxy) as client:
            resp = await client.get(f"{self.base_url}/speakers")
            resp.raise_for_status()
            return [s["full_name"] for s in resp.json()]


api_client = ApiClient()