import httpx
from dataclasses import dataclass, asdict

from config import API_BASE_URL, MOCK_MODE, PROXY_URL


@dataclass
class PerformanceCreate:
    full_name: str
    title: str
    event_date: str
    city: str
    venue_type: str
    source_url: str | None
    reported_by_self: bool = False
    source: str = "bot"


@dataclass
class NpsCreate:
    qr_token: str
    score: int
    comment: str | None


# --- моки очереди верификации: живут в памяти процесса на время MOCK_MODE ---
_MOCK_QUEUE = [
    {
        "id": 1, "full_name": "Иван Петров", "title": "HighLoad++",
        "event_date": "2026-06-15", "city": "Москва", "venue_type": "external",
        "source": "bot", "match_score": None, "candidates": [],
    },
    {
        "id": 2, "full_name": "Анна Смирнова", "title": "DevRel Conf",
        "event_date": "2026-07-01", "city": "Новосибирск", "venue_type": "internal",
        "source": "parser", "match_score": 0.87,
        "candidates": [
            {"id": 201, "speaker_id": 33, "full_name": "Анна Смирнова", "score": 0.87},
            {"id": 202, "speaker_id": 41, "full_name": "Анна Смирнова-Орлова", "score": 0.86},
        ],
    },
]


class ApiClient:
    def __init__(self):
        self.base_url = API_BASE_URL
        self.proxy = PROXY_URL if PROXY_URL else None

    async def create_performance(self, data: PerformanceCreate) -> dict:
        if MOCK_MODE:
            print(f"[MOCK] POST /performances -> {asdict(data)}")
            return {"id": 1, "status": "self_reported" if data.reported_by_self else "pending_verification"}
        async with httpx.AsyncClient(proxy=self.proxy) as client:
            resp = await client.post(f"{self.base_url}/performances", json=asdict(data))
            resp.raise_for_status()
            return resp.json()

    async def get_performance_by_qr_token(self, qr_token: str) -> dict | None:
        """
        Ищет выступление по QR-токену. QR привязан к конкретному Performance,
        а не к Event/Conference (см. архитектурное решение проекта: иначе на
        мультиспикерских конференциях непонятно, кого оценивает зритель).
        Backend отдаёт запись только если её статус — verified.
        """
        if MOCK_MODE:
            print(f"[MOCK] GET /performances/by-token/{qr_token}")
            return {"id": 1, "title": "Тестовая конференция", "event_date": "2026-08-25"}
        async with httpx.AsyncClient(proxy=self.proxy) as client:
            resp = await client.get(f"{self.base_url}/performances/by-token/{qr_token}")
            if resp.status_code == 404:
                return None
            resp.raise_for_status()
            return resp.json()

    async def submit_nps(self, data: NpsCreate) -> dict:
        if MOCK_MODE:
            print(f"[MOCK] POST /nps -> {asdict(data)}")
            return {"id": 1}
        async with httpx.AsyncClient(proxy=self.proxy) as client:
            resp = await client.post(f"{self.base_url}/nps", json=asdict(data))
            resp.raise_for_status()
            return resp.json()

    # --- верификация ---

    async def get_verification_queue(self) -> list[dict]:
        if MOCK_MODE:
            print("[MOCK] GET /verification-queue")
            return list(_MOCK_QUEUE)
        async with httpx.AsyncClient(proxy=self.proxy) as client:
            resp = await client.get(f"{self.base_url}/verification-queue")
            resp.raise_for_status()
            return resp.json()

    async def confirm_performance(self, performance_id: int, match_candidate_id: int | None = None) -> dict:
        if MOCK_MODE:
            print(f"[MOCK] PATCH /performances/{performance_id}/verify -> confirm (match_candidate_id={match_candidate_id})")
            _MOCK_QUEUE[:] = [item for item in _MOCK_QUEUE if item["id"] != performance_id]
            return {"id": performance_id, "status": "verified"}
        body = {"action": "confirm"}
        if match_candidate_id is not None:
            body["match_candidate_id"] = match_candidate_id
        async with httpx.AsyncClient(proxy=self.proxy) as client:
            resp = await client.patch(f"{self.base_url}/performances/{performance_id}/verify", json=body)
            resp.raise_for_status()
            return resp.json()

    async def reject_performance(self, performance_id: int) -> dict:
        if MOCK_MODE:
            print(f"[MOCK] PATCH /performances/{performance_id}/verify -> reject")
            _MOCK_QUEUE[:] = [item for item in _MOCK_QUEUE if item["id"] != performance_id]
            return {"id": performance_id, "status": "rejected"}
        async with httpx.AsyncClient(proxy=self.proxy) as client:
            resp = await client.patch(f"{self.base_url}/performances/{performance_id}/verify", json={"action": "reject"})
            resp.raise_for_status()
            return resp.json()

    async def update_performance(self, performance_id: int, updates: dict) -> dict:
        if MOCK_MODE:
            print(f"[MOCK] PATCH /performances/{performance_id} -> {updates}")
            for item in _MOCK_QUEUE:
                if item["id"] == performance_id:
                    item.update(updates)
            return {"id": performance_id, **updates}
        async with httpx.AsyncClient(proxy=self.proxy) as client:
            resp = await client.patch(f"{self.base_url}/performances/{performance_id}", json=updates)
            resp.raise_for_status()
            return resp.json()


api_client = ApiClient()