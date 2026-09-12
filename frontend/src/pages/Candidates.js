import { useState, useEffect } from 'react';
import { getCandidates } from '../api/speakers';

const Candidates = () => {
  const [candidatesList, setCandidatesList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    getCandidates()
      .then(setCandidatesList)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div style={{ padding: '20px' }}>Загрузка...</div>;
  if (error) return <div style={{ padding: '20px' }}>Ошибка загрузки: {error}</div>;

  return (
    <div id="candidates-tab" className="tab-content" style={{padding: '20px'}}>
      <div className="hero-section">
        <h1>
          <i className="fas fa-user-plus"></i> Кандидаты на продвижение
        </h1>
        <p>
          Эксперты с высоким потенциалом, готовые выходить на федеральные 
          конференции и ключевые мероприятия.
        </p>
      </div>

      <div className="speakers-grid">
        {candidatesList.map((candidate) => (
          <div className="speaker-card" key={candidate.id}>
            <div className="card-header">
              <span className="speaker-name">{candidate.name}</span>
              <span className="nps-badge">NPS {candidate.nps}</span>
            </div>
            <div className="speaker-meta">
              <span><i className="fas fa-map-marker-alt"></i> {candidate.city}</span>
              <span><i className="fas fa-microphone-alt"></i> {candidate.externalTalks} внеш. выступлений</span>
            </div>
            <div className="topics">
              {candidate.topics.map((topic, idx) => (
                <span className="topic-tag" key={idx}>{topic}</span>
              ))}
              <span className="topic-tag candidate-badge">
                Потенциал высокий
              </span>
            </div>
            <div style={{marginTop: '12px', color: '#2c9c8a', fontWeight: '600', fontSize: '0.85rem'}}>
              ↑ Кандидат на продвижение
            </div>
          </div>
        ))}
      </div>

      <div className="stat-card" style={{
        background: 'linear-gradient(135deg, #eef9f5, #e6f3ef)', 
        padding: '15px', 
        marginTop: '20px',
        textAlign: 'center'
      }}>
        <i className="fas fa-lightbulb" style={{color: '#2c9c8a', fontSize: '24px'}}></i>
      </div>
    </div>
  );
}
 
export default Candidates;