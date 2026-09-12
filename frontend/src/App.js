import { useState } from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import Navbar from "./components/navbar/Navbar";
import Header from "./components/header/Header";
import Home from "./pages/Home";
import Candidates from './pages/Candidates';
import ExternalFootprint from "./pages/ExternalFootprint";
import BlindZones from "./pages/BlindZones";
import ThematicProfile from "./pages/ThematicProfile";
import Mediateca from "./pages/Mediateca";
import Devrel from "./pages/profiles/Devrel";
import Speaker from "./pages/profiles/Speaker";
import Login from "./pages/Login";
import "./styles/main.css";

const TAB_COMPONENTS = {
  rating: Home,
  candidates: Candidates,
  external: ExternalFootprint,
  blindspots: BlindZones,
  topics: ThematicProfile,
  media: Mediateca,
};

function DevRelDashboard() {
  const [view, setView] = useState('dashboard'); // 'dashboard' | 'profile'
  const [activeTab, setActiveTab] = useState('rating');
  const ActiveTabComponent = TAB_COMPONENTS[activeTab];

  if (view === 'profile') {
    return (
      <>
        <Navbar onLogoClick={() => setView('dashboard')} />
        <Devrel />
      </>
    );
  }

  return (
    <>
      <Navbar onProfileClick={() => setView('profile')} />
      <Header activeTab={activeTab} onTabChange={setActiveTab} />
      <ActiveTabComponent />
    </>
  );
}

function AppContent() {
  const { user, loading } = useAuth();

  if (loading) {
    return <div style={{ padding: '40px', textAlign: 'center' }}>Загрузка...</div>;
  }

  if (!user) {
    return (
      <>
        <Navbar />
        <Login />
      </>
    );
  }

  if (user.role === 'speaker') {
    return (
      <>
        <Navbar />
        <Speaker />
      </>
    );
  }

  if (user.role === 'communicator') {
    return (
      <>
        <Navbar />
        <div style={{ padding: '40px', textAlign: 'center', maxWidth: '480px', margin: '0 auto' }}>
          <h2>Веб-доступ недоступен для этой роли</h2>
          <p>
            Региональные коммуникаторы вносят данные через Telegram-бота StarLift.
            Откройте бота и используйте команду <code>/report</code>, чтобы рассказать
            о выступлении.
          </p>
        </div>
      </>
    );
  }

  return <DevRelDashboard />;
}

function App() {
  return (
    <AuthProvider>
      <div className="App">
        <div className="bg-decoration"></div>
        <AppContent />
      </div>
    </AuthProvider>
  );
}

export default App;