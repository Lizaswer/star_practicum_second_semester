import { apiClient, MOCK_MODE } from './client';
import { speakersData, getCandidates as getMockCandidates } from '../data/speakersData';
import { blindSpotsData } from '../data/blindSpotsData';
import { externalFootprintStats } from '../data/externalFootprintData';

function mapSpeaker(raw) {
  return {
    id: raw.speaker_id ?? raw.id,
    name: raw.full_name,
    city: raw.city,
    nps: raw.avg_nps,
    topics: raw.topics || [],
    externalTalks: raw.external_talks_count ?? 0,
    potential: raw.is_recommended ?? false,
  };
}

function mapCandidate(raw) {
  return {
    ...mapSpeaker(raw),
    priority: raw.priority,
    promotionReason: raw.promotion_reason,
  };
}

function mapBlindSpot(raw) {
  return {
    type: raw.type, // 'region' | 'topic'
    label: raw.label,
    badgeText: raw.badge_text,
    icon: raw.type === 'region' ? 'map-marker-alt' : 'chart-line',
  };
}

function mapExternalFootprintStats(raw) {
  return {
    totalTalks: raw.total_talks,
    uniqueVenues: raw.unique_venues,
    growthPercent: raw.growth_percent,
  };
}

export async function getSpeakersRating() {
  if (MOCK_MODE) {
    return speakersData;
  }
  const raw = await apiClient.get('/dashboard/rating');
  return raw.map(mapSpeaker);
}

export async function getCandidates() {
  if (MOCK_MODE) {
    return getMockCandidates();
  }
  const raw = await apiClient.get('/dashboard/candidates');
  return raw.map(mapCandidate);
}

// НЕ отдельный API-вызов — вычисляется из уже загруженных данных.
// Вызывающий компонент должен сначала получить полный список спикеров
// и список кандидатов, а затем вызвать эту функцию с обоими массивами.
export function getExternalSpeakers(allSpeakers, candidates) {
  const candidateIds = new Set(candidates.map((c) => c.id));
  return allSpeakers.filter((s) => !candidateIds.has(s.id));
}

export async function getBlindSpots() {
  if (MOCK_MODE) {
    return blindSpotsData;
  }
  const raw = await apiClient.get('/dashboard/blind-spots');
  return raw.map(mapBlindSpot);
}

export async function getExternalFootprintStats() {
  if (MOCK_MODE) {
    return externalFootprintStats;
  }
  const raw = await apiClient.get('/dashboard/external-footprint-stats');
  return mapExternalFootprintStats(raw);
}
