import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { getMyStats, getMyEvents, getMyMedia } from '../../api/me';
import '../../styles/profile.css';

const AVAILABLE_TOPICS = ['Data Science', 'AI/ML', 'Backend', 'Mobile', 'Frontend', 'DevOps'];

const Speaker = () => {
  const { user, updateProfile } = useAuth();
  const [activeSection, setActiveSection] = useState('overview');

  const [profileForm, setProfileForm] = useState({ name: '', city: '', position: '', topics: [] });
  const [stats, setStats] = useState({ totalEvents: 0, avgNps: '—', totalAudience: 0, potentialScore: '—' });
  const [events, setEvents] = useState([]);
  const [media, setMedia] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    Promise.all([getMyStats(), getMyEvents(), getMyMedia()])
      .then(([s, e, m]) => {
        setStats(s);
        setEvents(e);
        setMedia(m);
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (user) {
      setProfileForm({
        name: user.full_name || '',
        city: user.city || '',
        position: user.position || '',
        topics: user.topics || [],
      });
    }
  }, [user]);

  const handleSaveSettings = async (e) => {
    e.preventDefault();
    try {
      await updateProfile({
        full_name: profileForm.name,
        city: profileForm.city,
        position: profileForm.position,
        topics: profileForm.topics,
      });
      alert('Изменения сохранены!');
    } catch (err) {
      alert('Не удалось сохранить изменения');
    }
  };

  const toggleTopic = (topic) => {
    setProfileForm((prev) => ({
      ...prev,
      topics: prev.topics.includes(topic)
        ? prev.topics.filter((t) => t !== topic)
        : [...prev.topics, topic],
    }));
  };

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

  const MEDIA_TYPE_STYLES = {
  video: { icon: 'fa-play-circle', gradient: 'linear-gradient(135deg, #2c9c8a, #1e7e6f)', label: 'Видео' },
  presentation: { icon: 'fa-file-powerpoint', gradient: 'linear-gradient(135deg, #f0a04b, #d4823a)', label: 'Презентация' },
  article: { icon: 'fa-file-alt', gradient: 'linear-gradient(135deg, #4a90d9, #3672b5)', label: 'Статья' },
  podcast: { icon: 'fa-headphones', gradient: 'linear-gradient(135deg, #9b6fd6, #7a51b8)', label: 'Подкаст' },
};

  const renderMedia = () => (
    <div className="profile-section active-section">
      <div className="section-header">
        <h2><i className="fas fa-photo-video"></i> Медиатека</h2>
      </div>
      <div style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))',
        gap: '16px',
      }}>
        {media.map(item => {
          const style = MEDIA_TYPE_STYLES[item.type] || MEDIA_TYPE_STYLES.article;
          return (
            <div
              key={item.id}
              style={{
                borderRadius: '16px',
                overflow: 'hidden',
                background: 'white',
                boxShadow: '0 4px 12px rgba(0,0,0,0.06)',
                cursor: 'pointer',
                transition: 'transform 0.2s ease, box-shadow 0.2s ease',
              }}
              onMouseEnter={(e) => {
                e.currentTarget.style.transform = 'translateY(-4px)';
                e.currentTarget.style.boxShadow = '0 10px 24px rgba(0,0,0,0.12)';
              }}
              onMouseLeave={(e) => {
                e.currentTarget.style.transform = 'translateY(0)';
                e.currentTarget.style.boxShadow = '0 4px 12px rgba(0,0,0,0.06)';
              }}
            >
              <div style={{
                background: style.gradient,
                aspectRatio: '1 / 1',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}>
                <i className={`fas ${style.icon}`} style={{ fontSize: '2.8rem', color: 'white' }}></i>
              </div>
              <div style={{ padding: '12px 14px' }}>
                <span style={{
                  fontSize: '0.7rem',
                  fontWeight: 600,
                  color: style.gradient.match(/#[0-9a-f]{6}/i)[0],
                  textTransform: 'uppercase',
                  letterSpacing: '0.3px',
                }}>
                  {style.label}
                </span>
                <h4 style={{ margin: '4px 0 0 0', fontSize: '0.9rem', lineHeight: 1.3 }}>{item.title}</h4>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );

  const renderFeedback = () => (
    <div className="profile-section active-section">
      <div className="section-header">
        <h2><i className="fas fa-star"></i> Обратная связь</h2>
      </div>
      <div className="empty-state">
        <p>Раздел в разработке — здесь будут отзывы и оценки от аудитории по вашим выступлениям.</p>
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
            value={profileForm.name}
            onChange={(e) => setProfileForm({...profileForm, name: e.target.value})}
          />
        </div>
        <div className="form-group">
          <label>Email</label>
          <input type="email" value={user?.email || ''} style={{background: '#f5f5f5'}} readOnly />
        </div>
        <div className="form-group">
          <label>Город</label>
          <input
            type="text"
            value={profileForm.city}
            onChange={(e) => setProfileForm({...profileForm, city: e.target.value})}
          />
        </div>
        <div className="form-group">
          <label>Должность</label>
          <input
            type="text"
            value={profileForm.position}
            onChange={(e) => setProfileForm({...profileForm, position: e.target.value})}
          />
        </div>
        <div className="form-group">
          <label>Темы выступлений</label>
          <div className="topics-selector">
            {AVAILABLE_TOPICS.map(topic => (
              <label className="topic-checkbox" key={topic}>
                <input
                  type="checkbox"
                  checked={profileForm.topics.includes(topic)}
                  onChange={() => toggleTopic(topic)}
                />
                {' '}{topic}
              </label>
            ))}
          </div>
        </div>
        <button type="submit" className="btn-primary">Сохранить изменения</button>
      </form>
    </div>
  );

  const renderContent = () => {
    if (loading) return <div style={{ padding: '20px' }}>Загрузка...</div>;
    if (error) return <div style={{ padding: '20px' }}>Ошибка загрузки: {error}</div>;

    switch(activeSection) {
      case 'overview': return renderOverview();
      case 'events': return renderEvents();
      case 'media': return renderMedia();
      case 'feedback': return renderFeedback();
      case 'settings': return renderSettings();
      default: return renderOverview();
    }
  };

  return (
    <div className="speaker-profile-container">
      <div className="profile-container">
        <aside className="profile-sidebar">
          <div className="profile-avatar">
            <div className="avatar-circle" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <i className="fas fa-user" style={{ fontSize: '2.5rem', color: 'white' }}></i>
            </div>
            <h3>{user?.full_name}</h3>
            <p className="profile-role">Спикер</p>
          </div>

          <nav className="profile-nav">
            <a href="#" className={`nav-item ${activeSection === 'overview' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('overview'); }}>
              <i className="fas fa-chart-line"></i> Обзор
            </a>
            <a href="#" className={`nav-item ${activeSection === 'events' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('events'); }}>
              <i className="fas fa-calendar-alt"></i> Мои выступления
            </a>
            <a href="#" className={`nav-item ${activeSection === 'media' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('media'); }}>
              <i className="fas fa-photo-video"></i> Медиатека
            </a>
            <a href="#" className={`nav-item ${activeSection === 'feedback' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('feedback'); }}>
              <i className="fas fa-star"></i> Обратная связь
            </a>
            <a href="#" className={`nav-item ${activeSection === 'settings' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('settings'); }}>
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

export default Speaker;