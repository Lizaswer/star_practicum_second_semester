import { apiClient, MOCK_MODE } from './client';
import { mediaMaterialsData } from '../data/mediaData';

const MEDIA_TYPE_ICONS = {
  video: 'fas fa-play-circle',
  slides: 'fas fa-file-powerpoint',
  podcast: 'fas fa-headphones',
  webinar: 'fas fa-chalkboard-user',
  article: 'fas fa-file-alt',
  other: 'fas fa-video',
};

function mapMediaItem(raw) {
  return {
    id: raw.id,
    icon: MEDIA_TYPE_ICONS[raw.media_type] || 'fas fa-file',
    title: raw.title,
    speaker: raw.speaker_full_name,
    source: raw.event_title || '',
  };
}

export async function getMediaItems() {
  if (MOCK_MODE) {
    return mediaMaterialsData;
  }
  const raw = await apiClient.get('/media');
  return raw.map(mapMediaItem);
}