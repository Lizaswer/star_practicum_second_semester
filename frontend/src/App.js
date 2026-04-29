import Header from "./components/header/Header";
import Navbar from "./components/navbar/Navbar";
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

function App() {
  return (
    <div className="App">
    <div className="bg-decoration"></div>

      <Navbar />
      <Header />
      {/*<Home />*/}
      {/*<Candidates />*/}
      {/*<ExternalFootprint />*/}
      {/*<BlindZones />*/}
      {/*<ThematicProfile />*/}
      {/*<Mediateca />*/}
      {/*<Devrel />*/}
      {/*<Speaker />*/}
      <Login />

      </div>
  );
}

export default App;