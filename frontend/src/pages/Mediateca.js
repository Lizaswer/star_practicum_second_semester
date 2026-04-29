import { speakersData } from '../data/speakersData';

const Mediateca = () => {
  const mediaMaterials = [
    {
      id: 1,
      icon: "fas fa-play-circle",
      title: "«Как ИИ меняет банкинг»",
      speaker: "Анна Воронцова",
      source: "конференция AI Journey 2025"
    },
    {
      id: 2,
      icon: "fas fa-file-powerpoint",
      title: "«Архитектура высоких нагрузок»",
      speaker: "Дмитрий Кузнецов",
      source: "митап Сбера"
    },
    {
      id: 3,
      icon: "fas fa-headphones",
      title: "Подкаст: «Карьерный путь инженера в Сбере»",
      speaker: "Елена Соколова",
      source: ""
    },
    {
      id: 4,
      icon: "fas fa-video",
      title: "Запись: ML в production",
      speaker: "экспертный трек DevRel 2026",
      source: ""
    },
    {
      id: 5,
      icon: "fas fa-chalkboard-user",
      title: "Вебинар: «Как подготовить спикера к внешней конференции»",
      speaker: "DevRel команда",
      source: ""
    }
  ];

  return ( 
    <div id="media-tab" className="tab-content" style={{padding: '20px'}}>
      <div className="hero-section">
        <h1><i className="fas fa-photo-video"></i> Медиатека</h1>
        <p>Центральное хранилище записей выступлений, презентаций и материалов для продвижения HR-бренда.</p>
      </div>
      
      <div className="media-list">
        {mediaMaterials.map((item) => (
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
        ))}
      </div>
    </div>
  );
}
 
export default Mediateca;