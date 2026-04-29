import React, { useState, useEffect } from 'react';
import '../../styles/profile.css';

const Speaker = () => {
  const [activeSection, setActiveSection] = useState('overview');
  const [user, setUser] = useState({
    name: 'Анна Иванова',
    email: 'devrel@sberbank.ru',  
    city: 'Москва',
    position: 'Спикер',  
    role: 'speaker'      
  });

  const [stats, setStats] = useState({
    totalEvents: 3,
    avgNps: 8.9,
    totalAudience: 750,
    potentialScore: 87
  });

  const [events, setEvents] = useState([
    { id: 1, name: 'DevRel Meetup 2026', date: '15.06.2026', audience: 120, nps: 9.2 },
    { id: 2, name: 'TechTalks Online', date: '20.05.2026', audience: 85, nps: 8.7 },
    { id: 3, name: 'Data Science Conference', date: '10.07.2025', audience: 95, nps: 8.9 }
  ]);

  const [media, setMedia] = useState([
    { id: 1, type: 'video', title: 'Вебинар: Как стать спикером' },
    { id: 2, type: 'presentation', title: 'Презентация: DevRel стратегия' },
    { id: 3, type: 'article', title: 'Статья: Работа с сообществом' }
  ]);

  useEffect(() => {
    const savedUser = localStorage.getItem('starlift_user');
    if (savedUser) {
      try {
        const userData = JSON.parse(savedUser);
        setUser(userData);
      } catch (e) {
        console.error('Ошибка загрузки пользователя', e);
      }
    }
  }, []);

  const handleSaveSettings = (e) => {
    e.preventDefault();
    localStorage.setItem('starlift_user', JSON.stringify(user));
    alert('Изменения сохранены!');
  };

  const handleLogout = () => {
    localStorage.removeItem('starlift_user');
    window.location.href = '/login';
  };

  // Рендер секции Обзор
  const renderOverview = () => (
    <div className="profile-section active-section">
      <div className="section-header">
        <h2><i className="fas fa-chart-line"></i> Обзор</h2>
        <p>Ваша статистика и достижения</p>
      </div>
      
      <div className="stats-cards-speaker">
        <div className="stat-card">
          <div className="stat-icon"><i className="fas fa-microphone-alt"></i></div>
          <div className="stat-info">
            <span className="stat-value">{stats.totalEvents}</span>
            <span className="stat-label">Выступлений</span>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon"><i className="fas fa-star"></i></div>
          <div className="stat-info">
            <span className="stat-value">{stats.avgNps}</span>
            <span className="stat-label">Средний NPS</span>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon"><i className="fas fa-users"></i></div>
          <div className="stat-info">
            <span className="stat-value">{stats.totalAudience}</span>
            <span className="stat-label">Всего слушателей</span>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon"><i className="fas fa-trophy"></i></div>
          <div className="stat-info">
            <span className="stat-value">{stats.potentialScore}</span>
            <span className="stat-label">Потенциал роста</span>
          </div>
        </div>
      </div>

      <div className="info-card">
        <h3><i className="fas fa-chart-simple"></i> Динамика выступлений</h3>
        <div className="chart-placeholder">
          <div className="chart-bars">
            {['Янв', 'Фев', 'Мар', 'Апр', 'Май', 'Июн'].map((month, idx) => (
              <div className="bar-item" key={month}>
                <div className="bar" style={{height: `${40 + idx * 5}px`}}></div>
                <span>{month}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );

  const renderEvents = () => (
    <div className="profile-section active-section">
      <div className="section-header">
        <h2><i className="fas fa-calendar-alt"></i> Мои выступления</h2>
      </div>
      <div className="events-list">
        {events.map(event => (
          <div className="event-item" key={event.id}>
            <div className="event-info">
              <h4>{event.name}</h4>
              <p><i className="fas fa-calendar-day"></i> {event.date}</p>
              <p><i className="fas fa-users"></i> {event.audience} слушателей</p>
            </div>
            <div className="event-rating">
              <span className="nps-badge">NPS {event.nps}</span>
            </div>
          </div>
        ))}
      </div>
    </div>
  );

  const renderMedia = () => (
    <div className="profile-section active-section">
      <div className="section-header">
        <h2><i className="fas fa-photo-video"></i> Медиатека</h2>
      </div>
      <div className="media-grid">
        {media.map(item => (
          <div className="media-item-card" key={item.id}>
            <i className="fas fa-file-alt"></i>
            <div className="media-info">
              <h4>{item.title}</h4>
            </div>
          </div>
        ))}
      </div>
    </div>
  );

  
  const renderSettings = () => (
    <div className="profile-section active-section">
      <div className="section-header">
        <h2><i className="fas fa-cog"></i> Настройки профиля</h2>
      </div>
      <form className="settings-form" onSubmit={handleSaveSettings}>
        <div className="form-group">
          <label>ФИО</label>
          <input 
            type="text" 
            value={user.name} 
            onChange={(e) => setUser({...user, name: e.target.value})}
          />
        </div>
        <div className="form-group">
          <label>Email</label>
          <input 
            type="email" 
            value={user.email} 
            onChange={(e) => setUser({...user, email: e.target.value})}
          />
        </div>
        <div className="form-group">
          <label>Город</label>
          <input 
            type="text" 
            value={user.city} 
            onChange={(e) => setUser({...user, city: e.target.value})}
          />
        </div>
        <div className="form-group">
          <label>Должность</label>
          <input 
            type="text" 
            value={user.position} 
            onChange={(e) => setUser({...user, position: e.target.value})}
          />
        </div>
        <div className="form-group">
          <label>Темы выступлений</label>
          <div className="topics-selector">
            {['Data Science', 'AI/ML', 'Backend', 'Mobile', 'Frontend', 'DevOps'].map(topic => (
              <label className="topic-checkbox" key={topic}>
                <input type="checkbox" value={topic} /> {topic}
              </label>
            ))}
          </div>
        </div>
        <button type="submit" className="btn-primary">Сохранить изменения</button>
      </form>
    </div>
  );

  const renderContent = () => {
    switch(activeSection) {
      case 'overview': return renderOverview();
      case 'events': return renderEvents();
      case 'media': return renderMedia();
      case 'settings': return renderSettings();
      default: return renderOverview();
    }
  };

  return (
    <div className="speaker-profile-container">
      <div className="profile-container">
        {/* Левая боковая панель */}
        <aside className="profile-sidebar">
          <div className="profile-avatar">
            <div className="avatar-circle">
              <i className="fas fa-user-circle"></i>
            </div>
            <h3>{user.name}</h3>
            <p className="profile-role">Спикер</p>
          </div>
          
          <nav className="profile-nav">
            <a 
              href="#" 
              className={`nav-item ${activeSection === 'overview' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('overview'); }}
            >
              <i className="fas fa-chart-line"></i> Обзор
            </a>
            <a 
              href="#" 
              className={`nav-item ${activeSection === 'events' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('events'); }}
            >
              <i className="fas fa-calendar-alt"></i> Мои выступления
            </a>
            <a 
              href="#" 
              className={`nav-item ${activeSection === 'media' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('media'); }}
            >
              <i className="fas fa-photo-video"></i> Медиатека
            </a>
            <a 
              href="#" 
              className={`nav-item ${activeSection === 'feedback' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('feedback'); }}
            >
              <i className="fas fa-star"></i> Обратная связь
            </a>
            <a 
              href="#" 
              className={`nav-item ${activeSection === 'settings' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('settings'); }}
            >
              <i className="fas fa-cog"></i> Настройки
            </a>
          </nav>
          
          <div className="logout-wrapper">
            
          </div>
        </aside>

        <div className="profile-content">
          {renderContent()}
        </div>
      </div>
    </div>
  );
};

export default Speaker;