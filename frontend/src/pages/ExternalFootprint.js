import { useState, useEffect } from 'react';
import { getSpeakersRating, getExternalFootprintStats } from '../api/speakers';

const ExternalFootprint = () => {
  const [speakers, setSpeakers] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    Promise.all([getSpeakersRating(), getExternalFootprintStats()])
      .then(([speakersData, statsData]) => {
        setSpeakers(speakersData);
        setStats(statsData);
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div style={{ padding: '20px' }}>Загрузка...</div>;
  if (error) return <div style={{ padding: '20px' }}>Ошибка загрузки: {error}</div>;

  return (
    <div id="external-tab" className="tab-content" style={{padding: '20px'}}>
      <div className="hero-section">
        <h1><i className="fas fa-globe"></i> Внешний след</h1>
        <p>Автоматический сбор выступлений на внешних конференциях, подкастах, митапах.</p>
      </div>
      
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-number">{stats.totalTalks}</div>
          <div>внешних выступлений в Q1 2026</div>
        </div>
        <div className="stat-card">
          <div className="stat-number">{stats.uniqueVenues}</div>
          <div>уникальных площадок</div>
        </div>
        <div className="stat-card">
          <div className="stat-number">+{stats.growthPercent}%</div>
          <div>рост видимости vs прошлый год</div>
        </div>
      </div>

      <h2 style={{margin: '2rem 0 1rem 0', fontSize: '1.5rem'}}>Спикеры с внешним следом</h2>

      <div className="speakers-grid">
        {speakers.map((speaker) => (
          <div className="speaker-card" key={speaker.id}>
            <div className="card-header">
              <span className="speaker-name">{speaker.name}</span>
            </div>
            <div className="speaker-meta">
              <span><i className="fas fa-map-marker-alt"></i> {speaker.city}</span>
              <span><i className="fas fa-microphone-alt"></i> {speaker.externalTalks} внеш. выступлений</span>
            </div>
            <div className="topics">
              {speaker.topics.map((topic, idx) => (
                <span className="topic-tag" key={idx}>{topic}</span>
              ))}
              {speaker.potential && (
                <span className="topic-tag candidate-badge">Потенциал высокий</span>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
 
export default ExternalFootprint;