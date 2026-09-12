import { useState, useEffect, useMemo } from 'react';
import { getSpeakersRating } from '../api/speakers';
import { downloadCsv } from '../utils/csv';

const Home = () => {
  const [speakers, setSpeakers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const [minNps, setMinNps] = useState('');
  const [cityFilter, setCityFilter] = useState('');
  const [topicFilter, setTopicFilter] = useState('');

  useEffect(() => {
    getSpeakersRating()
      .then(setSpeakers)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  const cities = useMemo(
    () => [...new Set(speakers.map((s) => s.city))].sort(),
    [speakers]
  );
  const topics = useMemo(
    () => [...new Set(speakers.flatMap((s) => s.topics))].sort(),
    [speakers]
  );

  const filteredSpeakers = useMemo(() => {
    return speakers.filter((s) => {
      if (minNps && s.nps < parseFloat(minNps)) return false;
      if (cityFilter && s.city !== cityFilter) return false;
      if (topicFilter && !s.topics.includes(topicFilter)) return false;
      return true;
    });
  }, [speakers, minNps, cityFilter, topicFilter]);

  const resetFilters = () => {
    setMinNps('');
    setCityFilter('');
    setTopicFilter('');
  };

  const handleExport = () => {
    const headers = ['ФИО', 'Город', 'NPS', 'Темы', 'Внешние выступления', 'Высокий потенциал'];
    const rows = filteredSpeakers.map((s) => [
      s.name,
      s.city,
      s.nps,
      s.topics.join('; '),
      s.externalTalks,
      s.potential ? 'Да' : 'Нет',
    ]);
    downloadCsv(`speakers_rating_${new Date().toISOString().slice(0, 10)}.csv`, headers, rows);
  };

  if (loading) return <div style={{ padding: '20px' }}>Загрузка...</div>;
  if (error) return <div style={{ padding: '20px' }}>Ошибка загрузки: {error}</div>;

  return (
    <div id="home-tab" className="tab-content" style={{padding: '20px'}}>
      <div className="hero-section">
        <h1><i className="fas fa-chart-line"></i> Рейтинг спикеров</h1>
        <p>Объективная оценка выступлений и активности спикеров.</p>
      </div>

      <div style={{
        display: 'flex',
        flexWrap: 'wrap',
        gap: '12px',
        alignItems: 'flex-end',
        margin: '1.5rem 0',
        padding: '16px',
        background: '#f0f7f5',
        borderRadius: '16px',
      }}>
        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600, marginBottom: '4px' }}>
            NPS не менее
          </label>
          <input
            type="number"
            min="0"
            max="10"
            step="0.1"
            placeholder="напр. 9"
            value={minNps}
            onChange={(e) => setMinNps(e.target.value)}
            style={{ padding: '8px 12px', borderRadius: '10px', border: '1px solid #d0dde3', width: '100px' }}
          />
        </div>

        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600, marginBottom: '4px' }}>
            Город
          </label>
          <select
            value={cityFilter}
            onChange={(e) => setCityFilter(e.target.value)}
            style={{ padding: '8px 12px', borderRadius: '10px', border: '1px solid #d0dde3' }}
          >
            <option value="">Все города</option>
            {cities.map((city) => <option key={city} value={city}>{city}</option>)}
          </select>
        </div>

        <div>
          <label style={{ display: 'block', fontSize: '0.8rem', fontWeight: 600, marginBottom: '4px' }}>
            Направление
          </label>
          <select
            value={topicFilter}
            onChange={(e) => setTopicFilter(e.target.value)}
            style={{ padding: '8px 12px', borderRadius: '10px', border: '1px solid #d0dde3' }}
          >
            <option value="">Все направления</option>
            {topics.map((topic) => <option key={topic} value={topic}>{topic}</option>)}
          </select>
        </div>

        <button
          onClick={resetFilters}
          style={{
            padding: '8px 16px',
            borderRadius: '10px',
            border: '1px solid #d0dde3',
            background: 'white',
            cursor: 'pointer',
            fontWeight: 600,
            color: '#5a6e7c',
          }}
        >
          Сбросить
        </button>

        <button
          onClick={handleExport}
          style={{
            padding: '8px 16px',
            borderRadius: '10px',
            border: 'none',
            background: 'linear-gradient(135deg, #2c9c8a, #1e7e6f)',
            color: 'white',
            cursor: 'pointer',
            fontWeight: 600,
            marginLeft: 'auto',
          }}
        >
          <i className="fas fa-file-csv"></i> Экспорт в CSV
        </button>
      </div>

      <h2 style={{margin: '1rem 0', fontSize: '1.5rem', textAlign: 'center'}}>
        Все спикеры ({filteredSpeakers.length})
      </h2>

      <div className="speakers-grid">
        {filteredSpeakers.map((speaker) => (
          <div className="speaker-card" key={speaker.id}>
            <div className="card-header">
              <span className="speaker-name">{speaker.name}</span>
              <span className="nps-badge">NPS {speaker.nps}</span>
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

export default Home;