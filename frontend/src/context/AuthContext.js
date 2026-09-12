import { createContext, useContext, useState, useEffect } from 'react';
import { apiClient, MOCK_MODE } from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('starlift_token');
    const storedUser = localStorage.getItem('starlift_user');
    if (token && storedUser) {
      setUser(JSON.parse(storedUser));
    }
    setLoading(false);
  }, []);

  async function login(email, password) {
    let response;
    if (MOCK_MODE) {
      // роль в моке жёстко привязана к email, чтобы протестировать оба сценария,
      // не давая пользователю выбирать её самому — так же, как должно быть в реальности
      const isDevRel = email.toLowerCase().includes('devrel');
      response = {
        token: 'mock-jwt-token',
        user: {
          email,
          role: isDevRel ? 'devrel' : 'speaker',
          full_name: isDevRel ? 'Анна Иванова' : 'Дмитрий Волков',
          city: 'Москва',
          position: isDevRel ? 'DevRel-менеджер' : 'Инженер',
          topics: [],
        },
      };
    } else {
      response = await apiClient.post('/auth/login', { email, password });
    }

    localStorage.setItem('starlift_token', response.token);
    localStorage.setItem('starlift_user', JSON.stringify(response.user));
    setUser(response.user);
    return response.user;
  }

  function logout() {
    localStorage.removeItem('starlift_token');
    localStorage.removeItem('starlift_user');
    setUser(null);
  }

  async function updateProfile(updates) {
    let updatedUser;
    if (MOCK_MODE) {
      updatedUser = { ...user, ...updates };
    } else {
      updatedUser = await apiClient.patch('/users/me', updates);
    }
    localStorage.setItem('starlift_user', JSON.stringify(updatedUser));
    setUser(updatedUser);
    return updatedUser;
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, logout, updateProfile, isAuthenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth должен использоваться внутри AuthProvider');
  return ctx;
}
