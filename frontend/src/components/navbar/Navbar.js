import "./style.css"
import { useAuth } from '../../context/AuthContext';

const ROLE_LABELS = {
  speaker: 'Спикер',
  devrel: 'DevRel',
  admin: 'Администратор',
  communicator: 'Коммуникатор',
};

const Navbar = ({ onProfileClick, onLogoClick }) => {
  const { user, logout } = useAuth();

  return (
    <header className="app-header">
      <div className="header-container">
        <div className="sber-logo" onClick={onLogoClick} style={{ cursor: onLogoClick ? 'pointer' : 'default' }}>
          <div className="logo-icon">
            <svg xmlns="http://www.w3.org/2000/svg" width="44" height="44" viewBox="0 0 48 48" fill="none">
              <defs>
                <clipPath id="logoClip">
                  <rect width="23.172413" height="23.172413" transform="translate(12.413574 12.413818)" fill="white" fillOpacity="0"/>
                </clipPath>
                <linearGradient x1="1.619638" y1="-0.000002" x2="46.380363" y2="48.000008" id="logoGradient" gradientUnits="userSpaceOnUse">
                  <stop stopColor="#64EE61"/>
                  <stop offset="1.000000" stopColor="#32B8D3"/>
                </linearGradient>
              </defs>
              <rect rx="16.000000" width="48.000000" height="48.000000" fill="url(#logoGradient)" fillOpacity="1.000000"/>
              <g clipPath="url(#logoClip)">
                <path d="M33.17 16.92C33.71 17.62 34.18 18.39 34.55 19.22L24 27L19.59 24.23L19.59 20.91L24 23.67L33.17 16.92Z" fill="#FFFFFF" fillOpacity="1.000000" fillRule="nonzero"/>
                <path d="M15.08 23.99C15.08 23.84 15.09 23.69 15.1 23.55L12.42 23.41C12.41 23.6 12.41 23.8 12.41 23.99C12.41 27.19 13.71 30.09 15.8 32.18L17.7 30.29C16.08 28.68 15.08 26.45 15.08 23.99Z" fill="#FFFFFF" fillOpacity="1.000000" fillRule="nonzero"/>
                <path d="M24 15.09C24.15 15.09 24.29 15.09 24.44 15.1L24.58 12.42C24.38 12.41 24.19 12.41 24 12.41C20.8 12.41 17.9 13.71 15.8 15.8L17.7 17.7C19.31 16.08 21.54 15.09 24 15.09Z" fill="#FFFFFF" fillOpacity="1.000000" fillRule="nonzero"/>
                <path d="M24.01 32.91C23.86 32.91 23.71 32.9 23.56 32.89L23.43 35.57C23.62 35.58 23.81 35.58 24.01 35.58C27.21 35.58 30.1 34.28 32.2 32.19L30.3 30.29C28.69 31.91 26.46 32.91 24.01 32.91Z" fill="#FFFFFF" fillOpacity="1.000000" fillRule="nonzero"/>
                <path d="M29.02 16.64L31.27 14.98C29.28 13.37 26.75 12.41 23.99 12.41L23.99 15.09C25.86 15.09 27.59 15.66 29.02 16.64Z" fill="#FFFFFF" fillOpacity="1.000000" fillRule="nonzero"/>
                <path d="M35.59 24C35.59 23.29 35.52 22.6 35.4 21.93L32.91 23.76C32.91 23.84 32.91 23.92 32.91 24C32.91 26.62 31.78 28.97 29.98 30.61L31.77 32.59C34.12 30.47 35.59 27.41 35.59 24Z" fill="#FFFFFF" fillOpacity="1.000000" fillRule="nonzero"/>
                <path d="M24 32.9C21.38 32.9 19.03 31.77 17.4 29.97L15.41 31.77C17.53 34.11 20.59 35.58 24 35.58L24 32.9Z" fill="#FFFFFF" fillOpacity="1.000000" fillRule="nonzero"/>
                <path d="M18.02 17.39L16.22 15.4C13.88 17.52 12.41 20.59 12.41 23.99L15.09 23.99C15.08 21.38 16.22 19.02 18.02 17.39Z" fill="#FFFFFF" fillOpacity="1.000000" fillRule="nonzero"/>
              </g>
            </svg>
          </div>
          <span className="logo-text">StarLift</span>
        </div>
        <div className="header-badge">
          <i className="fas fa-microphone-alt"></i>
          <span>Единая система скаутинга спикерских талантов</span>
        </div>

        {user && (
          <div className="user-menu" id="userMenu">
            <a href="#"
              id="profileLink"
              className="profile-link"
              onClick={(e) => { e.preventDefault(); onProfileClick && onProfileClick(); }}
            >
              <i className="fas fa-user-circle"></i> Личный кабинет
            </a>
            <span className="user-name" id="userName">{user.full_name || user.email}</span>
            <span className={`user-role ${user.role}`} id="userRole">
              {ROLE_LABELS[user.role] || user.role}
            </span>
            <button className="logout-btn" onClick={logout}>
              <i className="fas fa-sign-out-alt"></i> Выйти
            </button>
          </div>
        )}
      </div>
    </header>
  );
}

export default Navbar;