import { useState, useEffect } from 'react';
import { getSpeakersRating } from '../api/speakers';

const ThematicProfile = () => {
  const [speakers, setSpeakers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [expandedTopics, setExpandedTopics] = useState({});

  useEffect(() => {
    getSpeakersRating()
      .then(setSpeakers)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  const getSpeakersByTopic = (topic) => {
    return speakers.filter(speaker =>
      speaker.topics && speaker.topics.includes(topic)
    );
  };

  const toggleTopic = (topic) => {
    setExpandedTopics(prev => ({ ...prev, [topic]: !prev[topic] }));
  };

  const topics = ["Data Science", "Backend", "AI/ML", "Mobile", "Frontend", "DevOps"];

  if (loading) return <div style={{ padding: '20px' }}>Загрузка...</div>;
  if (error) return <div style={{ padding: '20px' }}>Ошибка загрузки: {error}</div>;

  return (
    <div id="topics-tab" className="tab-content" style={{padding: '20px'}}>
      <div className="hero-section">
        <h1><i className="fas fa-chart-pie"></i> Тематический профиль</h1>
        <p>Анализ экспертизы по направлениям: Data Science, Backend, AI/ML, Mobile, Architecture и другие.</p>
      </div>
      
      <div className="stats-grid">
        {topics.map((topic) => {
          const count = getSpeakersByTopic(topic).length;
          if (count === 0) return null;
          return (
            <div className="stat-card" key={topic} style={{cursor: 'pointer'}} onClick={() => toggleTopic(topic)}>
              <div className="stat-number">{count}</div>
              <div>{topic} экспертов</div>
            </div>
          );
        })}
      </div>

      {topics.map((topic) => {
        const topicSpeakers = getSpeakersByTopic(topic);
        if (topicSpeakers.length === 0) return null;
        
        return (
          <div key={topic} style={{marginTop: '2rem'}}>
            <h2 style={{
              fontSize: '1.5rem', 
              marginBottom: '1rem',
              paddingBottom: '0.5rem',
              borderBottom: '2px solid #2c9c8a',
              cursor: 'pointer',
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center'
            }} onClick={() => toggleTopic(topic)}>
              {topic} ({topicSpeakers.length})
              <span>{expandedTopics[topic] ? '▲' : '▼'}</span>
            </h2>
            
            {expandedTopics[topic] !== false && (
              <div className="speakers-grid">
                {topicSpeakers.map((speaker) => (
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
                      {speaker.topics.map((t, idx) => (
                        <span className="topic-tag" key={idx}>{t}</span>
                      ))}
                      {speaker.potential && (
                        <span className="topic-tag candidate-badge">Потенциал высокий</span>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        );
      })}
    </div>
  );
}
 
export default ThematicProfile;