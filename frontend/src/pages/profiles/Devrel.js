import React, { useState, useEffect } from 'react';
import { speakersData, getCandidates, getExternalSpeakers } from '../../data/speakersData';
import '../../styles/profile.css';

const DevRel = () => {
  const [activeSection, setActiveSection] = useState('overview');
  const [searchTerm, setSearchTerm] = useState('');
  const [user, setUser] = useState({
    name: 'Анна Иванова',
    email: 'devrel@sberbank.ru',
    city: 'Москва',
    position: 'DevRel-менеджер',
    role: 'devrel'
  });
  
  const [events, setEvents] = useState([
    { id: 1, name: 'DevRel Meetup 2026', date: '15.06.2026', speakers: 12, status: 'planned' },
    { id: 2, name: 'TechTalks Online', date: '20.05.2026', speakers: 8, status: 'completed' },
    { id: 3, name: 'Data Science Conference', date: '10.07.2026', speakers: 25, status: 'planned' }
  ]);

  const stats = {
    totalSpeakers: speakersData.length,
    totalEvents: events.reduce((sum, e) => sum + e.speakers, 0),
    avgNps: (speakersData.reduce((sum, s) => sum + s.nps, 0) / speakersData.length).toFixed(1),
    activeRegions: [...new Set(speakersData.map(s => s.city))].length
  };

  const candidates = getCandidates();
  const externalSpeakers = getExternalSpeakers();

  
  const filterSpeakers = (speakersList) => {
    if (!searchTerm) return speakersList;
    return speakersList.filter(speaker =>
      speaker.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      speaker.city.toLowerCase().includes(searchTerm.toLowerCase())
    );
  };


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

  const handlePromote = (speaker) => {
    alert(`Спикер ${speaker.name} выдвинут на продвижение!`);
  };

  // Функция для получения инициалов
  const getInitials = (name) => {
    return name
      .split(' ')
      .map(word => word[0])
      .join('')
      .toUpperCase()
      .slice(0, 2);
  };

  
  const getAvatarColor = (name) => {
    const colors = [
      '#FF6B6B', '#4ECDC4', '#45B7D1', '#96CEB4', '#FFEAA7',
      '#DDA0DD', '#98D8C8', '#F7B05C', '#B5EAD7', '#C7CEEA',
      '#FFB347', '#87CEEB', '#FF9F9F', '#77DD77', '#FFB74D'
    ];
    const index = name.split('').reduce((acc, char) => acc + char.charCodeAt(0), 0);
    return colors[index % colors.length];
  };

  
  const renderOverview = () => (
    <div className="profile-section active-section">
      <div className="section-header">
        <h2><i className="fas fa-chart-line"></i> Обзор</h2>
        <p>Статистика по спикерам и мероприятиям</p>
      </div>
      
      <div className="stats-cards">
        <div className="stat-card">
          <div className="stat-icon"><i className="fas fa-users"></i></div>
          <div className="stat-info">
            <span className="stat-value">{stats.totalSpeakers}</span>
            <span className="stat-label">Всего спикеров</span>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon"><i className="fas fa-calendar-alt"></i></div>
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
          <div className="stat-icon"><i className="fas fa-globe"></i></div>
          <div className="stat-info">
            <span className="stat-value">{stats.activeRegions}</span>
            <span className="stat-label">Активных регионов</span>
          </div>
        </div>
      </div>

      <div className="info-card">
        <h3><i className="fas fa-chart-simple"></i> Динамика выступлений по месяцам</h3>
        <div className="chart-placeholder">
          <div className="chart-bars">
            {['Янв', 'Фев', 'Мар', 'Апр', 'Май', 'Июн'].map((month, idx) => (
              <div className="bar-item" key={month}>
                <div className="bar" style={{height: `${45 + idx * 8}px`}}></div>
                <span>{month}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      <div className="info-card">
        <h3><i className="fas fa-eye-slash"></i> Слепые зоны</h3>
        <ul className="blindspots-list">
          <li><i className="fas fa-map-marker-alt"></i> Владивосток — 0 активных спикеров</li>
          <li><i className="fas fa-map-marker-alt"></i> Калининград — требуется поддержка</li>
          <li><i className="fas fa-chart-line"></i> Frontend — дефицит экспертов</li>
        </ul>
      </div>
    </div>
  );

  const renderSpeakers = () => {
    const filteredCandidates = filterSpeakers(candidates);
    const filteredExternal = filterSpeakers(externalSpeakers);

    return (
      <div className="profile-section active-section">
        <div className="section-header">
          <h2><i className="fas fa-users"></i> Спикеры</h2>
          <input 
            type="text" 
            placeholder="Поиск спикера по имени или городу..." 
            className="search-input"
            style={{ minWidth: '300px', width: 'auto' }}
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>

      
        {filteredCandidates.length > 0 && (
          <div className="speakers-category">
            <div className="category-header">
              <div className="category-title">
                <i className="fas fa-rocket"></i>
                <h3>Кандидаты на продвижение</h3>
              </div>
              <span className="category-count">{filteredCandidates.length}</span>
            </div>
            <div className="speakers-grid">
              {filteredCandidates.map(candidate => (
                <div className="speaker-card" key={candidate.id}>
                  <div className="speaker-card-header">
                    <div className="speaker-avatar" style={{ background: getAvatarColor(candidate.name) }}>
                      <span className="avatar-initials">{getInitials(candidate.name)}</span>
                    </div>
                    <div className="speaker-badges">
                      <span className="nps-badge">
                        <i className="fas fa-star"></i> NPS {candidate.nps}
                      </span>
                      <span className="talks-badge">
                        <i className="fas fa-microphone"></i> {candidate.externalTalks} выст.
                      </span>
                    </div>
                  </div>
                  <div className="speaker-card-body">
                    <h4 className="speaker-name">{candidate.name}</h4>
                    <p className="speaker-location">
                      <i className="fas fa-map-marker-alt"></i> {candidate.city}
                    </p>
                    <div className="speaker-topics">
                      {candidate.topics.map((topic, idx) => (
                        <span className="topic-tag" key={idx}>{topic}</span>
                      ))}
                    </div>
                  </div>
                  <div className="speaker-card-footer">
                    <button 
                      className="promote-btn"
                      onClick={() => handlePromote(candidate)}
                    >
                      <i className="fas fa-arrow-up"></i>
                      Выдвинуть
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

      
        {filteredExternal.length > 0 && (
          <div className="speakers-category">
            <div className="category-header">
              <div className="category-title">
                <i className="fas fa-external-link-alt"></i>
                <h3>Внешний след</h3>
              </div>
              <span className="category-count">{filteredExternal.length}</span>
            </div>
            <div className="speakers-grid">
              {filteredExternal.map(speaker => (
                <div className="speaker-card external" key={speaker.id}>
                  <div className="speaker-card-header">
                    <div className="speaker-avatar" style={{ background: getAvatarColor(speaker.name) }}>
                      <span className="avatar-initials">{getInitials(speaker.name)}</span>
                    </div>
                    <div className="speaker-badges">
                      <span className="nps-badge">
                        <i className="fas fa-star"></i> NPS {speaker.nps}
                      </span>
                      <span className="talks-badge">
                        <i className="fas fa-microphone"></i> {speaker.externalTalks} выст.
                      </span>
                    </div>
                  </div>
                  <div className="speaker-card-body">
                    <h4 className="speaker-name">{speaker.name}</h4>
                    <p className="speaker-location">
                      <i className="fas fa-map-marker-alt"></i> {speaker.city}
                    </p>
                    <div className="speaker-topics">
                      {speaker.topics.map((topic, idx) => (
                        <span className="topic-tag" key={idx}>{topic}</span>
                      ))}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {filteredCandidates.length === 0 && filteredExternal.length === 0 && (
          <div className="empty-state">
            <i className="fas fa-search"></i>
            <p>Ничего не найдено</p>
          </div>
        )}
      </div>
    );
  };

  const renderEvents = () => (
    <div className="profile-section active-section">
      <div className="section-header">
        <h2><i className="fas fa-calendar-alt"></i> Мероприятия</h2>
        <button className="btn-add" onClick={() => alert('Форма создания мероприятия')}>
          <i className="fas fa-plus"></i> Создать мероприятие
        </button>
      </div>
      <div className="events-list">
        {events.map(event => (
          <div className="event-item" key={event.id}>
            <div className="event-info">
              <h4>{event.name}</h4>
              <p><i className="fas fa-calendar-day"></i> {event.date}</p>
              <p><i className="fas fa-users"></i> {event.speakers} спикеров</p>
            </div>
            <div className="event-status">
              <span className={`status-badge ${event.status}`}>
                {event.status === 'planned' ? 'Планируется' : 'Завершено'}
              </span>
            </div>
          </div>
        ))}
      </div>
    </div>
  );

  const renderAnalytics = () => {
    const allSpeakers = [...candidates, ...externalSpeakers];
    const topSpeakers = [...allSpeakers]
      .sort((a, b) => b.nps - a.nps)
      .slice(0, 5);
    
    const regionActivity = allSpeakers.reduce((acc, s) => {
      acc[s.city] = (acc[s.city] || 0) + s.externalTalks;
      return acc;
    }, {});
    
    const topRegions = Object.entries(regionActivity)
      .sort((a, b) => b[1] - a[1])
      .slice(0, 5);

    return (
      <div className="profile-section active-section">
        <div className="section-header">
          <h2><i className="fas fa-chart-pie"></i> Аналитика</h2>
        </div>
        <div className="analytics-cards">
          <div className="analytics-card">
            <h4>Топ-5 спикеров по NPS</h4>
            <ul>
              {topSpeakers.map((speaker, idx) => (
                <li key={speaker.id}>{idx+1}. {speaker.name} — NPS {speaker.nps}</li>
              ))}
            </ul>
          </div>
          <div className="analytics-card">
            <h4>Регионы с наибольшей активностью</h4>
            <ul>
              {topRegions.map(([city, count], idx) => (
                <li key={city}>{idx+1}. {city} — {count} выступлений</li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    );
  };

  const renderSettings = () => (
    <div className="profile-section active-section">
      <div className="section-header">
        <h2><i className="fas fa-cog"></i> Настройки профиля</h2>
      </div>
      <form className="settings-form" onSubmit={handleSaveSettings}>
        <div className="form-row">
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
              style={{background: '#f5f5f5'}} 
              readOnly 
            />
          </div>
        </div>
        <div className="form-row">
          <div className="form-group">
            <label>Город</label>
            <input 
              type="text" 
              value={user.city} 
              onChange={(e) => setUser({...user, city: e.target.value})}
            />
          </div>
          <div className="form-group">
            <label>Отдел</label>
            <input 
              type="text" 
              value={user.position} 
              onChange={(e) => setUser({...user, position: e.target.value})}
            />
          </div>
        </div>
        <button type="submit" className="btn-primary">Сохранить изменения</button>
      </form>
    </div>
  );

  const renderContent = () => {
    switch(activeSection) {
      case 'overview': return renderOverview();
      case 'speakers': return renderSpeakers();
      case 'events': return renderEvents();
      case 'analytics': return renderAnalytics();
      case 'settings': return renderSettings();
      default: return renderOverview();
    }
  };

  return (
    <div className="devrel-profile-container">
      <div className="profile-container">
        <aside className="profile-sidebar">
          <div className="profile-avatar">
            <div className="avatar-circle">
              <i className="fas fa-user-circle"></i>
            </div>
            <h3>{user.name}</h3>
            <p className="profile-role">DevRel</p>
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
              className={`nav-item ${activeSection === 'speakers' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('speakers'); }}
            >
              <i className="fas fa-users"></i> Спикеры
            </a>
            <a 
              href="#" 
              className={`nav-item ${activeSection === 'events' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('events'); }}
            >
              <i className="fas fa-calendar-alt"></i> Мероприятия
            </a>
            <a 
              href="#" 
              className={`nav-item ${activeSection === 'analytics' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('analytics'); }}
            >
              <i className="fas fa-chart-pie"></i> Аналитика
            </a>
            <a 
              href="#" 
              className={`nav-item ${activeSection === 'settings' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('settings'); }}
            >
              <i className="fas fa-cog"></i> Настройки
            </a>
          </nav>
        </aside>

        <div className="profile-content">
          {renderContent()}
        </div>
      </div>
    </div>
  );
};

export default DevRel;