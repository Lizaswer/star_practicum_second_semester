import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { apiClient, MOCK_MODE } from '../api/client';
import '../styles/auth.css';

const Login = () => {
  const [activeTab, setActiveTab] = useState('login');
  const [error, setError] = useState('');
  const { login } = useAuth();

  const [loginData, setLoginData] = useState({ email: '', password: '' });
  const [registerData, setRegisterData] = useState({
    fullName: '', email: '', city: '', position: '', password: '', confirmPassword: ''
  });

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    const { email, password } = loginData;

    if (!email || !password) {
      setError('Пожалуйста, заполните все поля');
      return;
    }

    try {
      await login(email, password);
      // редирект не нужен: после успешного login() состояние user в AuthContext
      // обновится само, и App.js сам решит, что рендерить дальше
    } catch (err) {
      setError('Неверный email или пароль');
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    setError('');
    const { fullName, email, city, position, password, confirmPassword } = registerData;

    if (!fullName || !email || !password) {
      setError('Пожалуйста, заполните обязательные поля');
      return;
    }
    if (password !== confirmPassword) {
      setError('Пароли не совпадают');
      return;
    }
    if (password.length < 6) {
      setError('Пароль должен содержать минимум 6 символов');
      return;
    }

    try {
      if (MOCK_MODE) {
        // роль всегда 'speaker' — только backend/администратор может выдать роль DevRel
        await login(email, password);
        return;
      }
      await apiClient.post('/auth/register', {
        full_name: fullName, email, city, position, password,
      });
      await login(email, password);
    } catch (err) {
      setError('Не удалось зарегистрироваться. Возможно, этот email уже занят.');
    }
  };

  return (
    <div className="auth-page">
      <div className="bg-decoration"></div>
      <div className="main-content">
        <div className="auth-container">
          <div className="auth-tabs">
            <button className={`auth-tab-btn ${activeTab === 'login' ? 'active' : ''}`} onClick={() => setActiveTab('login')}>Вход</button>
            <button className={`auth-tab-btn ${activeTab === 'register' ? 'active' : ''}`} onClick={() => setActiveTab('register')}>Регистрация</button>
          </div>

          {error && <div style={{color: '#c0392b', margin: '10px 0', fontSize: '0.9rem'}}>{error}</div>}

          {activeTab === 'login' && (
            <div className="auth-form active-form">
              <form onSubmit={handleLogin}>
                <div className="form-group">
                  <label><i className="fas fa-envelope"></i> Email</label>
                  <input type="email" placeholder="example@sberbank.ru"
                    value={loginData.email}
                    onChange={(e) => setLoginData(prev => ({ ...prev, email: e.target.value }))}
                    required />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-lock"></i> Пароль</label>
                  <input type="password" placeholder="••••••••"
                    value={loginData.password}
                    onChange={(e) => setLoginData(prev => ({ ...prev, password: e.target.value }))}
                    required />
                </div>
                <button type="submit" className="btn-primary">Войти в систему</button>
              </form>
              <div className="demo-hint">
                <i className="fas fa-info-circle"></i>
                <span>Нет аккаунта?</span>
                <button
                  onClick={() => setActiveTab('register')}
                  style={{
                    background: 'none',
                    border: 'none',
                    padding: 0,
                    margin: 0,
                    color: '#2c9c8a',
                    fontWeight: 600,
                    fontSize: 'inherit',
                    fontFamily: 'inherit',
                    cursor: 'pointer',
                    textDecoration: 'underline',
                  }}
                >
                  Зарегистрируйтесь
                </button>
              </div>
            </div>
          )}

          {activeTab === 'register' && (
            <div className="auth-form active-form">
              <form onSubmit={handleRegister}>
                <div className="form-group">
                  <label><i className="fas fa-user"></i> ФИО</label>
                  <input type="text" placeholder="Иванов Иван Иванович"
                    value={registerData.fullName}
                    onChange={(e) => setRegisterData(prev => ({ ...prev, fullName: e.target.value }))}
                    required />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-envelope"></i> Email</label>
                  <input type="email" placeholder="example@sberbank.ru"
                    value={registerData.email}
                    onChange={(e) => setRegisterData(prev => ({ ...prev, email: e.target.value }))}
                    required />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-building"></i> Город</label>
                  <input type="text" placeholder="Москва, Санкт-Петербург, Новосибирск..."
                    value={registerData.city}
                    onChange={(e) => setRegisterData(prev => ({ ...prev, city: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-briefcase"></i> Должность / Отдел</label>
                  <input type="text" placeholder="Ведущий инженер, Data Science"
                    value={registerData.position}
                    onChange={(e) => setRegisterData(prev => ({ ...prev, position: e.target.value }))} />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-lock"></i> Пароль</label>
                  <input type="password" placeholder="минимум 6 символов"
                    value={registerData.password}
                    onChange={(e) => setRegisterData(prev => ({ ...prev, password: e.target.value }))}
                    required />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-lock"></i> Подтверждение пароля</label>
                  <input type="password" placeholder="повторите пароль"
                    value={registerData.confirmPassword}
                    onChange={(e) => setRegisterData(prev => ({ ...prev, confirmPassword: e.target.value }))}
                    required />
                </div>
                <button type="submit" className="btn-primary">Зарегистрироваться</button>
              </form>
              <div className="demo-hint">
                <i className="fas fa-shield-alt"></i>
                <span>Регистрация доступна только для роли «Спикер». Доступ DevRel выдаётся администратором отдельно.</span>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Login;
