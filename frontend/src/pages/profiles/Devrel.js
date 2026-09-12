import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { getSpeakersRating, getCandidates, getExternalSpeakers } from '../../api/speakers';
import { getEvents } from '../../api/events';
import '../../styles/profile.css';
import { getVerificationQueue, updatePerformance, submitEvaluation, confirmPerformance, rejectPerformance } from '../../api/verification';

const DevRel = () => {
  const { user, updateProfile } = useAuth();
  const [activeSection, setActiveSection] = useState('overview');
  const [searchTerm, setSearchTerm] = useState('');
  const [profileForm, setProfileForm] = useState({ name: '', city: '', position: '' });

  const [allSpeakers, setAllSpeakers] = useState([]);
  const [candidates, setCandidates] = useState([]);
  const [externalSpeakers, setExternalSpeakers] = useState([]);
  const [events, setEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [verificationQueue, setVerificationQueue] = useState([]);
  const [expandedItemId, setExpandedItemId] = useState(null);
  const [editForm, setEditForm] = useState({});
  const [selectedCandidateId, setSelectedCandidateId] = useState(null);
  const [evaluationForm, setEvaluationForm] = useState({
    scoreStructure: 3, scoreExpertise: 3, scoreDelivery: 3, scoreAudience: 3, scoreMaterials: 3,
    recommend: false, comment: '',
});

  useEffect(() => {
  Promise.all([getSpeakersRating(), getCandidates(), getEvents(), getVerificationQueue()])
    .then(([speakers, cand, evs, queue]) => {
      setAllSpeakers(speakers);
      setCandidates(cand);
      setExternalSpeakers(getExternalSpeakers(speakers, cand));
      setEvents(evs);
      setVerificationQueue(queue);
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
      });
    }
  }, [user]);

  const stats = {
    totalSpeakers: allSpeakers.length,
    totalEvents: events.reduce((sum, e) => sum + e.speakers, 0),
    avgNps: allSpeakers.length
      ? (allSpeakers.reduce((sum, s) => sum + s.nps, 0) / allSpeakers.length).toFixed(1)
      : '—',
    activeRegions: [...new Set(allSpeakers.map(s => s.city))].length,
  };

  const filterSpeakers = (speakersList) => {
    if (!searchTerm) return speakersList;
    return speakersList.filter(speaker =>
      speaker.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      speaker.city.toLowerCase().includes(searchTerm.toLowerCase())
    );
  };

  const handleSaveSettings = async (e) => {
    e.preventDefault();
    try {
      await updateProfile({
        full_name: profileForm.name,
        city: profileForm.city,
        position: profileForm.position,
      });
      alert('Изменения сохранены!');
    } catch (err) {
      alert('Не удалось сохранить изменения');
    }
  };

  const handlePromote = (speaker) => {
    // TODO: нужен реальный эндпоинт для действия "выдвинуть на продвижение",
    // пока не описан в контракте — уточнить у аналитика
    alert(`Спикер ${speaker.name} выдвинут на продвижение!`);
  };

  const openEvaluation = (item) => {
    setExpandedItemId(item.id);
    setEditForm({ fullName: item.fullName, title: item.title, city: item.city, eventDate: item.eventDate || '' });
    // Если кандидат ровно один — выбираем его сразу, лишний клик не нужен.
    // Если кандидатов несколько (или нет вовсе, например для self-report/repeat-report) —
    // ничего не выбираем: во втором случае match_candidate_id просто не понадобится.
    setSelectedCandidateId(item.candidates?.length === 1 ? item.candidates[0].id : null);
    setEvaluationForm({
      scoreStructure: 3, scoreExpertise: 3, scoreDelivery: 3, scoreAudience: 3, scoreMaterials: 3,
      recommend: false, comment: '',
    });
  };

  const closeEvaluation = () => {
    setExpandedItemId(null);
    setSelectedCandidateId(null);
  };

  const handleSaveEdits = async (id) => {
    try {
      await updatePerformance(id, {
        full_name: editForm.fullName,
        title: editForm.title,
        city: editForm.city,
        event_date: editForm.eventDate || null,
      });
      setVerificationQueue((prev) =>
        prev.map((i) => (i.id === id ? { ...i, fullName: editForm.fullName, title: editForm.title, city: editForm.city, eventDate: editForm.eventDate } : i))
      );
      alert('Изменения сохранены');
    } catch (err) {
      alert('Не удалось сохранить изменения');
    }
  };

  const handleConfirm = async (id) => {
    const item = verificationQueue.find((i) => i.id === id);
    if (item?.candidates?.length > 1 && !selectedCandidateId) {
      alert('Выберите спикера из списка кандидатов');
      return;
    }
    try {
      // Сначала подтверждаем сам факт выступления — эта операция может провалиться
      // (например, если кандидат не выбран однозначно). Оценку сохраняем только
      // после того, как подтверждение прошло успешно, чтобы не оставлять в базе
      // оценку без подтверждённого выступления.
      await confirmPerformance(id, selectedCandidateId);
      await submitEvaluation(id, evaluationForm);
      setVerificationQueue((prev) => prev.filter((i) => i.id !== id));
      setExpandedItemId(null);
      setSelectedCandidateId(null);
    } catch (err) {
      alert('Не удалось подтвердить запись: ' + err.message);
    }
  };

  const handleReject = async (id) => {
    try {
      await rejectPerformance(id);
      setVerificationQueue((prev) => prev.filter((i) => i.id !== id));
      setExpandedItemId(null);
      setSelectedCandidateId(null);
    } catch (err) {
      alert('Не удалось отклонить запись');
    }
  };

  const getInitials = (name) => {
    return name.split(' ').map(word => word[0]).join('').toUpperCase().slice(0, 2);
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
        {/* ⚠ Декоративная заглушка — высоты столбцов не связаны с реальными данными.
            Нужен отдельный эндпоинт с помесячной статистикой, если этот график
            должен показывать реальные цифры, а не иллюстрацию. */}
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
                    <button className="promote-btn" onClick={() => handlePromote(candidate)}>
                      <i className="fas fa-arrow-up"></i> Выдвинуть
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
    const combined = [...candidates, ...externalSpeakers];
    const topSpeakers = [...combined].sort((a, b) => b.nps - a.nps).slice(0, 5);

    const regionActivity = combined.reduce((acc, s) => {
      acc[s.city] = (acc[s.city] || 0) + s.externalTalks;
      return acc;
    }, {});
    const topRegions = Object.entries(regionActivity).sort((a, b) => b[1] - a[1]).slice(0, 5);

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

    const EVALUATION_CRITERIA = [
    { key: 'scoreStructure', label: 'Структура доклада' },
    { key: 'scoreExpertise', label: 'Экспертиза' },
    { key: 'scoreDelivery', label: 'Подача материала' },
    { key: 'scoreAudience', label: 'Работа с аудиторией' },
    { key: 'scoreMaterials', label: 'Качество материалов' },
  ];

  const renderVerification = () => (
    <div className="profile-section active-section">
      <div className="section-header">
        <h2><i className="fas fa-check-double"></i> Очередь верификации</h2>
        <span className="category-count">{verificationQueue.length}</span>
      </div>

      {verificationQueue.length === 0 && (
        <div className="empty-state">
          <i className="fas fa-check-circle"></i>
          <p>Очередь пуста — все записи обработаны</p>
        </div>
      )}

      <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
        {verificationQueue.map((item) => {
          const isExpanded = expandedItemId === item.id;
          const hasMultipleCandidates = (item.candidates?.length || 0) > 1;
          return (
            <div key={item.id} style={{
              background: 'white', borderRadius: '16px', padding: '16px',
              boxShadow: '0 2px 8px rgba(0,0,0,0.06)',
            }}>
              {!isExpanded ? (
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <div>
                    <strong>{item.fullName}</strong> — {item.title}
                    <div style={{ fontSize: '0.8rem', color: '#7a9a9a', marginTop: '4px' }}>
                      Источник: {item.source}
                      {item.matchScore !== null && ` · Совпадение: ${Math.round(item.matchScore * 100)}%`}
                      {item.city && ` · ${item.city}`}
                      {item.eventDate && ` · ${item.eventDate}`}
                    </div>
                  </div>
                  <div style={{ display: 'flex', gap: '8px' }}>
                    <button className="promote-btn" onClick={() => openEvaluation(item)}>
                      <i className="fas fa-star"></i> Оценить и подтвердить
                    </button>
                    <button
                      onClick={() => handleReject(item.id)}
                      style={{ padding: '10px 16px', borderRadius: '10px', border: '1px solid #e08a8a', background: 'white', color: '#c0392b', cursor: 'pointer', fontWeight: 600 }}
                    >
                      Отклонить
                    </button>
                  </div>
                </div>
              ) : (
                <div>
                  <h4 style={{ marginBottom: '12px' }}>Редактирование записи</h4>
                  <div className="form-row">
                    <div className="form-group">
                      <label>ФИО</label>
                      <input type="text" value={editForm.fullName}
                        onChange={(e) => setEditForm({ ...editForm, fullName: e.target.value })} />
                    </div>
                    <div className="form-group">
                      <label>Мероприятие</label>
                      <input type="text" value={editForm.title}
                        onChange={(e) => setEditForm({ ...editForm, title: e.target.value })} />
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group">
                      <label>Город</label>
                      <input type="text" value={editForm.city}
                        onChange={(e) => setEditForm({ ...editForm, city: e.target.value })} />
                    </div>
                    <div className="form-group">
                      <label>Дата</label>
                      <input type="date" value={editForm.eventDate}
                        onChange={(e) => setEditForm({ ...editForm, eventDate: e.target.value })} />
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => handleSaveEdits(item.id)}
                    style={{ padding: '8px 16px', borderRadius: '10px', border: '1px solid #2c9c8a', background: 'white', color: '#2c9c8a', cursor: 'pointer', fontWeight: 600, marginBottom: '20px' }}
                  >
                    Сохранить изменения
                  </button>

                  {item.candidates?.length > 0 && (
                    <>
                      <h4 style={{ marginBottom: '12px', borderTop: '1px solid #eef2f2', paddingTop: '16px' }}>
                        Выбор спикера
                      </h4>
                      <div className="form-group">
                        {item.candidates.map((c) => (
                          <label key={c.id} style={{ display: 'block', marginBottom: '8px', cursor: 'pointer' }}>
                            <input
                              type="radio"
                              name={`candidate-${item.id}`}
                              checked={selectedCandidateId === c.id}
                              onChange={() => setSelectedCandidateId(c.id)}
                            />
                            {' '}{c.fullName} — совпадение {Math.round(c.score * 100)}%
                          </label>
                        ))}
                      </div>
                    </>
                  )}

                  <h4 style={{ marginBottom: '12px', borderTop: '1px solid #eef2f2', paddingTop: '16px' }}>
                    Карточка оценки
                  </h4>
                  {EVALUATION_CRITERIA.map((crit) => (
                    <div className="form-group" key={crit.key}>
                      <label>{crit.label}: {evaluationForm[crit.key]}</label>
                      <input
                        type="range" min="1" max="5" step="1"
                        value={evaluationForm[crit.key]}
                        onChange={(e) => setEvaluationForm({ ...evaluationForm, [crit.key]: parseInt(e.target.value) })}
                        style={{ width: '100%' }}
                      />
                    </div>
                  ))}
                  <div className="form-group">
                    <label>
                      <input
                        type="checkbox"
                        checked={evaluationForm.recommend}
                        onChange={(e) => setEvaluationForm({ ...evaluationForm, recommend: e.target.checked })}
                      />
                      {' '}Рекомендую спикера
                    </label>
                  </div>
                  <div className="form-group">
                    <label>Комментарий</label>
                    <textarea
                      rows="3"
                      value={evaluationForm.comment}
                      onChange={(e) => setEvaluationForm({ ...evaluationForm, comment: e.target.value })}
                      style={{ width: '100%', padding: '10px', borderRadius: '10px', border: '2px solid #e8edf2', fontFamily: 'inherit' }}
                      maxLength={1000}
                    />
                  </div>

                  <div style={{ display: 'flex', gap: '8px', marginTop: '12px' }}>
                    <button
                      className="btn-primary"
                      onClick={() => handleConfirm(item.id)}
                      disabled={hasMultipleCandidates && !selectedCandidateId}
                      style={{ flex: 1, opacity: (hasMultipleCandidates && !selectedCandidateId) ? 0.5 : 1 }}
                    >
                      <i className="fas fa-check"></i> Подтвердить с оценкой
                    </button>
                    <button
                      onClick={closeEvaluation}
                      style={{ padding: '10px 16px', borderRadius: '40px', border: '1px solid #d0dde3', background: 'white', cursor: 'pointer', fontWeight: 600 }}
                    >
                      Отмена
                    </button>
                  </div>
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );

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
              value={profileForm.name}
              onChange={(e) => setProfileForm({...profileForm, name: e.target.value})}
            />
          </div>
          <div className="form-group">
            <label>Email</label>
            <input type="email" value={user?.email || ''} style={{background: '#f5f5f5'}} readOnly />
          </div>
        </div>
        <div className="form-row">
          <div className="form-group">
            <label>Город</label>
            <input
              type="text"
              value={profileForm.city}
              onChange={(e) => setProfileForm({...profileForm, city: e.target.value})}
            />
          </div>
          <div className="form-group">
            <label>Отдел</label>
            <input
              type="text"
              value={profileForm.position}
              onChange={(e) => setProfileForm({...profileForm, position: e.target.value})}
            />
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
      case 'speakers': return renderSpeakers();
      case 'verification': return renderVerification();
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
            <h3>{user?.full_name}</h3>
            <p className="profile-role">DevRel</p>
          </div>
          <nav className="profile-nav">
            <a href="#" className={`nav-item ${activeSection === 'overview' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('overview'); }}>
              <i className="fas fa-chart-line"></i> Обзор
            </a>
            <a href="#" className={`nav-item ${activeSection === 'speakers' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('speakers'); }}>
              <i className="fas fa-users"></i> Спикеры
            </a>
            <a href="#" className={`nav-item ${activeSection === 'verification' ? 'active' : ''}`}
                onClick={(e) => { e.preventDefault(); setActiveSection('verification'); }}>
                <i className="fas fa-check-double"></i> Верификация
                {verificationQueue.length > 0 && (
                  <span style={{
                    marginLeft: '8px', background: '#e08a4a', color: 'white',
                    borderRadius: '10px', padding: '1px 8px', fontSize: '0.75rem',
                  }}>
                    {verificationQueue.length}
                  </span>
                )}
              </a>
              <a href="#" className={`nav-item ${activeSection === 'events' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('events'); }}>
              <i className="fas fa-calendar-alt"></i> Мероприятия
            </a>
            <a href="#" className={`nav-item ${activeSection === 'analytics' ? 'active' : ''}`}
              onClick={(e) => { e.preventDefault(); setActiveSection('analytics'); }}>
              <i className="fas fa-chart-pie"></i> Аналитика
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

export default DevRel;