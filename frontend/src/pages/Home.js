import { speakersData, getCandidates, getHighPotential } from '../data/speakersData';

const Home = () => {
  return (
    <div id="home-tab" className="tab-content" style={{padding: '20px'}}>
      <div className="hero-section">
        <h1><i className="fas fa-chart-line"></i> Рейтинг спикеров</h1>
        <p>Объективная оценка выступлений и активности спикеров.</p>
      </div>

      <h2 style={{margin: '2rem 0 1rem 0', fontSize: '1.5rem',  textAlign: 'center'}}>Все спикеры</h2>

      <div className="speakers-grid">
        {speakersData.map((speaker) => (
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