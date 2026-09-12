import { apiClient, MOCK_MODE } from './client';

const _mockQueue = [
  {
    id: 1, full_name: 'Иван Петров', title: 'HighLoad++', event_date: '2026-06-15',
    city: 'Москва', venue_type: 'external', source: 'bot', match_score: null,
    candidates: [],
  },
  {
    id: 2, full_name: 'Юрий Карпов', title: 'HolyJS 2026 Spring', event_date: null,
    city: '', venue_type: 'external', source: 'parser', match_score: 0.91,
    candidates: [
      { id: 101, speaker_id: 55, full_name: 'Юрий Карпов', score: 0.91 },
      { id: 102, speaker_id: 78, full_name: 'Юрий Карпов-Смирнов', score: 0.87 },
    ],
  },
];

function mapQueueItem(raw) {
  return {
    id: raw.id,
    fullName: raw.full_name,
    title: raw.title,
    eventDate: raw.event_date,
    city: raw.city,
    venueType: raw.venue_type,
    source: raw.source,
    matchScore: raw.match_score,
    candidates: (raw.candidates || []).map((c) => ({
      id: c.id,
      speakerId: c.speaker_id,
      fullName: c.full_name,
      score: c.score,
    })),
  };
}

export async function getVerificationQueue() {
  if (MOCK_MODE) {
    return _mockQueue.map(mapQueueItem);
  }
  const raw = await apiClient.get('/verification-queue');
  return raw.map(mapQueueItem);
}

export async function updatePerformance(id, updates) {
  if (MOCK_MODE) {
    const item = _mockQueue.find((i) => i.id === id);
    if (item) Object.assign(item, updates);
    return { id, ...updates };
  }
  return apiClient.patch(`/performances/${id}`, updates);
}

export async function submitEvaluation(performanceId, evaluation) {
  // evaluation: { scoreStructure, scoreExpertise, scoreDelivery, scoreAudience, scoreMaterials, recommend, comment }
  if (MOCK_MODE) {
    console.log(`[MOCK] POST /evaluations for performance ${performanceId}`, evaluation);
    return { id: Math.floor(Math.random() * 1000) };
  }
  return apiClient.post('/evaluations', {
    performance_id: performanceId,
    score_structure: evaluation.scoreStructure,
    score_expertise: evaluation.scoreExpertise,
    score_delivery: evaluation.scoreDelivery,
    score_audience: evaluation.scoreAudience,
    score_materials: evaluation.scoreMaterials,
    recommend: evaluation.recommend,
    comment: evaluation.comment,
  });
}

export async function confirmPerformance(id, matchCandidateId) {
  if (MOCK_MODE) {
    const idx = _mockQueue.findIndex((i) => i.id === id);
    if (idx !== -1) _mockQueue.splice(idx, 1);
    return { id, status: 'verified' };
  }
  const body = { action: 'confirm' };
  if (matchCandidateId != null) body.match_candidate_id = matchCandidateId;
  return apiClient.patch(`/performances/${id}/verify`, body);
}

export async function rejectPerformance(id) {
  if (MOCK_MODE) {
    const idx = _mockQueue.findIndex((i) => i.id === id);
    if (idx !== -1) _mockQueue.splice(idx, 1);
    return { id, status: 'rejected' };
  }
  return apiClient.patch(`/performances/${id}/verify`, { action: 'reject' });
}