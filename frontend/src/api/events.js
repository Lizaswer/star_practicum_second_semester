import { apiClient, MOCK_MODE } from './client';

const mockEvents = [
  { id: 1, name: 'DevRel Meetup 2026', date: '15.06.2026', speakers: 12, status: 'planned' },
  { id: 2, name: 'TechTalks Online', date: '20.05.2026', speakers: 8, status: 'completed' },
  { id: 3, name: 'Data Science Conference', date: '10.07.2026', speakers: 25, status: 'planned' },
];

function mapEvent(raw) {
  return {
    id: raw.id,
    name: raw.title,
    date: raw.event_date,
    speakers: raw.speakers_count ?? 0,
    status: raw.status,
  };
}

export async function getEvents() {
  if (MOCK_MODE) {
    return mockEvents;
  }
  const raw = await apiClient.get('/events');
  return raw.map(mapEvent);
}
