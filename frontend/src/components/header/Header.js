import "./style.css"

const Header = () => {
  return ( 
    
    <div className="dashboard-curve">
        <div className="tabs-container" id="tabsContainer">
          <button className="tab-btn active" data-tab="rating">
            <i className="fas fa-trophy"></i> Рейтинг спикеров
          </button>
          <button className="tab-btn" data-tab="candidates">
            <i className="fas fa-user-plus"></i> Кандидаты на продвижение
          </button>
          <button className="tab-btn" data-tab="external">
            <i className="fas fa-globe"></i> Внешний след
          </button>
          <button className="tab-btn" data-tab="blindspots">
            <i className="fas fa-eye-slash"></i> Слепые зоны
          </button>
          <button className="tab-btn" data-tab="topics">
            <i className="fas fa-chart-pie"></i> Тематический профиль
          </button>
          <button className="tab-btn" data-tab="media">
            <i className="fas fa-photo-video"></i> Медиатека
          </button>
        </div>
      </div>
    );
}

        
export default Header;