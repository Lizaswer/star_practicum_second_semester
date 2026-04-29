const BlindZones = () => {
  return ( 
    <div id="blindspots-tab" className="tab-content" style={{padding: '20px'}}>
      <div className="hero-section">
        <h1><i className="fas fa-eye-slash"></i> Слепые зоны</h1>
        <p>Регионы и направления, где требуется усиление спикерского пула. Приоритеты для DevRel и HR-бренда.</p>
      </div>
      
      <div className="stats-grid">
        <div className="stat-card">
          <i className="fas fa-map-marker-alt" style={{color: '#2c9c8a'}}></i> 
          <strong>Владивосток</strong>
          <br />
          <span className="region-badge">0 активных спикеров</span>
        </div>
        
        <div className="stat-card">
          <i className="fas fa-map-marker-alt" style={{color: '#2c9c8a'}}></i> 
          <strong>Калининград</strong>
          <br />
          <span className="region-badge">0 активных спикеров</span>
        </div>
        
        <div className="stat-card">
          <i className="fas fa-map-marker-alt" style={{color: '#2c9c8a'}}></i> 
          <strong>Томск</strong>
          <br />
          <span className="region-badge">1 начинающий спикер</span>
        </div>
        
        <div className="stat-card">
          <i className="fas fa-chart-line" style={{color: '#2c9c8a'}}></i> 
          <strong>Frontend</strong>
          <br />
          <span className="region-badge">дефицит экспертов</span>
        </div>
      </div>
      
      <div className="info-box">
        <i className="fas fa-bullhorn"></i> 
        <strong>DevRel-план:</strong> запуск менторской программы в регионах до Q3 2026.
      </div>
    </div>
  );
}
 
export default BlindZones;