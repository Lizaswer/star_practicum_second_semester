import { apiClient, MOCK_MODE } from './client';

// ⚠️ /me/stats, /me/performances, /me/media — придуманные эндпоинты,
// их нет ни в ТЗ, ни в текущем контракте. Нужно согласовать с аналитиком
// и Разработчиком A, особенно поле potentialScore (число 0-100) —
// оно нигде не определено в схеме.

const mockStats = { totalEvents: 3, avgNps: 8.9, totalAudience: 750, potentialScore: 87 };

const mockMyEvents = [
  { id: 1, name: 'DevRel Meetup 2026', date: '15.06.2026', audience: 120, nps: 9.2 },
  { id: 2, name: 'TechTalks Online', date: '20.05.2026', audience: 85, nps: 8.7 },
  { id: 3, name: 'Data Science Conference', date: '10.07.2025', audience: 95, nps: 8.9 },
];

const mockMyMedia = [
  { id: 1, type: 'video', title: 'Вебинар: Как стать спикером' },
  { id: 2, type: 'presentation', title: 'Презентация: DevRel стратегия' },
  { id: 3, type: 'article', title: 'Статья: Работа с сообществом' },
];

function mapMyEvent(raw) {
  return {
    id: raw.id,
    name: raw.title,
    date: raw.event_date,
    audience: raw.audience_count ?? 0,
    nps: raw.nps_score,
  };
}

export async function getMyStats() {
  if (MOCK_MODE) return mockStats;
  return apiClient.get('/me/stats');
}

export async function getMyEvents() {
  if (MOCK_MODE) return mockMyEvents;
  const raw = await apiClient.get('/me/performances');
  return raw.map(mapMyEvent);
}

export async function getMyMedia() {
  if (MOCK_MODE) return mockMyMedia;
  return apiClient.get('/me/media');
}
