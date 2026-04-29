import React from 'react';

const SpeakerCard = ({ speaker, showPotentialBadge = false, showPromoteButton = false, onPromote }) => {
  

  const getInitials = (name) => {
    return name
      .split(' ')
      .map(word => word[0])
      .join('')
      .toUpperCase()
      .slice(0, 2);
  };


  const getAvatarColor = (name) => {
    const colors = ['#FF6B6B', '#4ECDC4', '#45B7D1', '#96CEB4', '#FFEAA7', '#DDA0DD', '#98D8C8', '#F7B05C', '#87CEEB', '#FFB347'];
    const index = name.split('').reduce((acc, char) => acc + char.charCodeAt(0), 0);
    return colors[index % colors.length];
  };

  return (
    <div className={`speaker-card ${showPromoteButton ? 'candidate-card' : 'external-card'}`}>
      {/* Верхняя часть с аватаром и бейджами */}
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
          {speaker.topics.slice(0, 3).map((topic, idx) => (
            <span className="topic-tag" key={idx}>{topic}</span>
          ))}
        </div>
      </div>

  
      {showPotentialBadge && (
        <div className="speaker-potential">
          <span className="potential-badge">
            📊 Потенциал {speaker.potential ? '🔥 высокий' : '⚡ средний'}
          </span>
          {speaker.potential && (
            <span className="candidate-badge">
              <i className="fas fa-arrow-up"></i> Кандидат на продвижение
            </span>
          )}
        </div>
      )}

  
      {showPromoteButton && (
        <div className="speaker-card-footer">
          <button className="promote-btn" onClick={() => onPromote?.(speaker)}>
            <i className="fas fa-arrow-up"></i>
            Выдвинуть
          </button>
        </div>
      )}
    </div>
  );
};

export default SpeakerCard;