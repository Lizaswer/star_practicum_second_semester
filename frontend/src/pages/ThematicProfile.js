import { useState } from 'react';
import { speakersData } from '../data/speakersData';

const ThematicProfile = () => {
  const [expandedTopics, setExpandedTopics] = useState({});
  
  const getSpeakersByTopic = (topic) => {
    return speakersData.filter(speaker => 
      speaker.topics && speaker.topics.includes(topic)
    );
  };

  const toggleTopic = (topic) => {
    setExpandedTopics(prev => ({ ...prev, [topic]: !prev[topic] }));
  };

  const topics = ["Data Science", "Backend", "AI/ML", "Mobile", "Frontend", "DevOps"];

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
        const speakers = getSpeakersByTopic(topic);
        if (speakers.length === 0) return null;
        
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
              {topic} ({speakers.length})
              <span>{expandedTopics[topic] ? '▲' : '▼'}</span>
            </h2>
            
            {expandedTopics[topic] !== false && (
              <div className="speakers-grid">
                {speakers.map((speaker) => (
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