import { useState, useEffect } from 'react';
import { getBlindSpots } from '../api/speakers';

const BlindZones = () => {
  const [blindSpots, setBlindSpots] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    getBlindSpots()
      .then(setBlindSpots)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div style={{ padding: '20px' }}>Загрузка...</div>;
  if (error) return <div style={{ padding: '20px' }}>Ошибка загрузки: {error}</div>;

  return (
    <div id="blindspots-tab" className="tab-content" style={{padding: '20px'}}>
      <div className="hero-section">
        <h1><i className="fas fa-eye-slash"></i> Слепые зоны</h1>
        <p>Регионы и направления, где требуется усиление спикерского пула. Приоритеты для DevRel и HR-бренда.</p>
      </div>

      <div className="stats-grid">
        {blindSpots.map((spot, idx) => (
          <div className="stat-card" key={idx}>
            <i className={`fas fa-${spot.icon}`} style={{color: '#2c9c8a'}}></i>
            <strong>{spot.label}</strong>
            <br />
            <span className="region-badge">{spot.badgeText}</span>
          </div>
        ))}
      </div>

      <div className="info-box">
        <i className="fas fa-bullhorn"></i>
        <strong>DevRel-план:</strong> запуск менторской программы в регионах до Q3 2026.
      </div>
    </div>
  );
}
 
export default BlindZones;