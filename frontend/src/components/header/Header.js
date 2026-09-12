import "./style.css"

const TABS = [
  { key: 'rating', icon: 'fa-trophy', label: 'Рейтинг спикеров' },
  { key: 'candidates', icon: 'fa-user-plus', label: 'Кандидаты на продвижение' },
  { key: 'external', icon: 'fa-globe', label: 'Внешний след' },
  { key: 'blindspots', icon: 'fa-eye-slash', label: 'Слепые зоны' },
  { key: 'topics', icon: 'fa-chart-pie', label: 'Тематический профиль' },
  { key: 'media', icon: 'fa-photo-video', label: 'Медиатека' },
];

const Header = ({ activeTab, onTabChange }) => {
  return (
    <div className="dashboard-curve">
      <div className="tabs-container" id="tabsContainer">
        {TABS.map((tab) => (
          <button
            key={tab.key}
            className={`tab-btn ${activeTab === tab.key ? 'active' : ''}`}
            onClick={() => onTabChange(tab.key)}
          >
            <i className={`fas ${tab.icon}`}></i> {tab.label}
          </button>
        ))}
      </div>
    </div>
  );
}

export default Header;
