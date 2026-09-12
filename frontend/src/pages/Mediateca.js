import { useState, useEffect } from 'react';
import { getMediaItems } from '../api/media';

const Mediateca = () => {
  const [mediaMaterials, setMediaMaterials] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');

  useEffect(() => {
    getMediaItems()
      .then(setMediaMaterials)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div style={{ padding: '20px' }}>Загрузка...</div>;
  if (error) return <div style={{ padding: '20px' }}>Ошибка загрузки: {error}</div>;

  const filteredMaterials = mediaMaterials.filter((item) => {
    const query = searchQuery.trim().toLowerCase();
    if (!query) return true;
    return (
      item.title.toLowerCase().includes(query) ||
      item.speaker.toLowerCase().includes(query) ||
      (item.source && item.source.toLowerCase().includes(query))
    );
  });

  return (
    <div id="media-tab" className="tab-content" style={{padding: '20px'}}>
      <div className="hero-section">
        <h1><i className="fas fa-photo-video"></i> Медиатека</h1>
        <p>Центральное хранилище записей выступлений, презентаций и материалов для продвижения HR-бренда.</p>
      </div>

      <div style={{margin: '1rem 0'}}>
        <input
          type="text"
          placeholder="Поиск по названию, спикеру или мероприятию..."
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          style={{
            width: '100%',
            padding: '10px 14px',
            borderRadius: '8px',
            border: '1px solid #d0dde3',
            fontSize: '0.9rem',
          }}
        />
      </div>

      <div className="media-list">
        {filteredMaterials.length === 0 ? (
          <div style={{padding: '20px', textAlign: 'center', color: '#6e8b9b'}}>
            Ничего не найдено
          </div>
        ) : (
          filteredMaterials.map((item) => (
            <div className="media-item" key={item.id}>
              <i className={item.icon} style={{color: '#2c9c8a', fontSize: '1.2rem'}}></i>
              <div>
                <strong>{item.title}</strong>
                <br />
                <span style={{fontSize: '0.75rem', color: '#6e8b9b'}}>
                  {item.speaker}{item.source && `, ${item.source}`}
                </span>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
 
export default Mediateca;