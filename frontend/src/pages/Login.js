// src/pages/Login.js
import React, { useState, useEffect } from 'react';
import '../styles/auth.css';

const Login = () => {
  const [activeTab, setActiveTab] = useState('login');
  const [loginData, setLoginData] = useState({
    email: '',
    password: '',
    role: 'speaker'
  });
  const [registerData, setRegisterData] = useState({
    fullName: '',
    email: '',
    city: '',
    position: '',
    role: 'speaker',
    password: '',
    confirmPassword: ''
  });

  useEffect(() => {
    const user = localStorage.getItem('starlift_user');
    if (user) {
      const userData = JSON.parse(user);
      if (userData.isAuthenticated) {
        redirectToRolePage(userData.role);
      }
    }
  }, []);

  const redirectToRolePage = (role) => {
    if (role === 'speaker') {
      window.location.href = '/speaker';
    } else {
      window.location.href = '/devrel';
    }
  };

  const handleLogin = (e) => {
    e.preventDefault();
    const { email, password, role } = loginData;

    if (!email || !password) {
      alert('Пожалуйста, заполните все поля');
      return;
    }

    const existingUser = localStorage.getItem(`user_${email}`);

    if (!existingUser) {
      alert('Пользователь с таким email не найден. Пожалуйста, зарегистрируйтесь.');
      return;
    }

    const userData = JSON.parse(existingUser);

    if (userData.password !== password) {
      alert('Неверный пароль');
      return;
    }

    if (userData.role !== role) {
      alert(`Вы зарегистрированы как ${userData.role === 'speaker' ? 'Спикер' : 'DevRel'}. Пожалуйста, выберите правильную роль.`);
      return;
    }

    const sessionData = {
      ...userData,
      isAuthenticated: true,
      loginTime: new Date().toISOString()
    };

    localStorage.setItem('starlift_user', JSON.stringify(sessionData));
    redirectToRolePage(role);
  };

  const handleRegister = (e) => {
    e.preventDefault();
    const { fullName, email, city, position, role, password, confirmPassword } = registerData;

    if (!fullName || !email || !password) {
      alert('Пожалуйста, заполните обязательные поля');
      return;
    }

    if (password !== confirmPassword) {
      alert('Пароли не совпадают');
      return;
    }

    if (password.length < 6) {
      alert('Пароль должен содержать минимум 6 символов');
      return;
    }

    const existingUser = localStorage.getItem(`user_${email}`);
    if (existingUser) {
      alert('Пользователь с таким email уже зарегистрирован. Пожалуйста, войдите.');
      return;
    }

    const userData = {
      email,
      role,
      name: fullName,
      city: city || '',
      position: position || '',
      password,
      registrationDate: new Date().toISOString()
    };

    localStorage.setItem(`user_${email}`, JSON.stringify(userData));

    const sessionData = {
      ...userData,
      isAuthenticated: true,
      loginTime: new Date().toISOString()
    };
    localStorage.setItem('starlift_user', JSON.stringify(sessionData));

    alert('Регистрация успешно завершена!');
    redirectToRolePage(role);
  };

  const handleLoginChange = (field, value) => {
    setLoginData(prev => ({ ...prev, [field]: value }));
  };

  const handleRegisterChange = (field, value) => {
    setRegisterData(prev => ({ ...prev, [field]: value }));
  };

  return (
    <div className="auth-page">
      <div className="bg-decoration"></div>

      {/* УБРАН ХЕДЕР! ТЕПЕРЬ ТОЛЬКО ФОРМА ВХОДА */}

      <div className="main-content">
        <div className="auth-container">
          <div className="auth-tabs">
            <button 
              className={`auth-tab-btn ${activeTab === 'login' ? 'active' : ''}`}
              onClick={() => setActiveTab('login')}
            >
              Вход
            </button>
            <button 
              className={`auth-tab-btn ${activeTab === 'register' ? 'active' : ''}`}
              onClick={() => setActiveTab('register')}
            >
              Регистрация
            </button>
          </div>

          {activeTab === 'login' && (
            <div className="auth-form active-form">
              <form onSubmit={handleLogin}>
                <div className="form-group">
                  <label><i className="fas fa-envelope"></i> Email</label>
                  <input 
                    type="email" 
                    placeholder="example@sberbank.ru"
                    value={loginData.email}
                    onChange={(e) => handleLoginChange('email', e.target.value)}
                    required
                  />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-lock"></i> Пароль</label>
                  <input 
                    type="password" 
                    placeholder="••••••••"
                    value={loginData.password}
                    onChange={(e) => handleLoginChange('password', e.target.value)}
                    required
                  />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-user-tag"></i> Роль</label>
                  <select 
                    value={loginData.role}
                    onChange={(e) => handleLoginChange('role', e.target.value)}
                  >
                    <option value="speaker">Спикер</option>
                    <option value="devrel">DevRel / Комьюнити-менеджер</option>
                  </select>
                </div>
                <button type="submit" className="btn-primary">Войти в систему</button>
              </form>
              <div className="demo-hint">
                <i className="fas fa-info-circle"></i>
                <span>Нет аккаунта?</span>
                <button className="link-btn" onClick={() => setActiveTab('register')}>Зарегистрируйтесь</button>
              </div>
            </div>
          )}

          {activeTab === 'register' && (
            <div className="auth-form active-form">
              <form onSubmit={handleRegister}>
                <div className="form-group">
                  <label><i className="fas fa-user"></i> ФИО</label>
                  <input 
                    type="text" 
                    placeholder="Иванов Иван Иванович"
                    value={registerData.fullName}
                    onChange={(e) => handleRegisterChange('fullName', e.target.value)}
                    required
                  />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-envelope"></i> Email</label>
                  <input 
                    type="email" 
                    placeholder="example@sberbank.ru"
                    value={registerData.email}
                    onChange={(e) => handleRegisterChange('email', e.target.value)}
                    required
                  />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-building"></i> Город</label>
                  <input 
                    type="text" 
                    placeholder="Москва, Санкт-Петербург, Новосибирск..."
                    value={registerData.city}
                    onChange={(e) => handleRegisterChange('city', e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-briefcase"></i> Должность / Отдел</label>
                  <input 
                    type="text" 
                    placeholder="Ведущий инженер, Data Science"
                    value={registerData.position}
                    onChange={(e) => handleRegisterChange('position', e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-user-tag"></i> Регистрация как</label>
                  <select 
                    value={registerData.role}
                    onChange={(e) => handleRegisterChange('role', e.target.value)}
                  >
                    <option value="speaker">Спикер</option>
                    <option value="devrel">DevRel / Комьюнити-менеджер</option>
                  </select>
                </div>
                <div className="form-group">
                  <label><i className="fas fa-lock"></i> Пароль</label>
                  <input 
                    type="password" 
                    placeholder="минимум 6 символов"
                    value={registerData.password}
                    onChange={(e) => handleRegisterChange('password', e.target.value)}
                    required
                  />
                </div>
                <div className="form-group">
                  <label><i className="fas fa-lock"></i> Подтверждение пароля</label>
                  <input 
                    type="password" 
                    placeholder="повторите пароль"
                    value={registerData.confirmPassword}
                    onChange={(e) => handleRegisterChange('confirmPassword', e.target.value)}
                    required
                  />
                </div>
                <button type="submit" className="btn-primary">Зарегистрироваться</button>
              </form>
              <div className="demo-hint">
                <i className="fas fa-shield-alt"></i>
                <span>Уже есть аккаунт?</span>
                <button className="link-btn" onClick={() => setActiveTab('login')}>Войдите</button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Login;