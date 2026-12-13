import FactionView from './components/FactionView.tsx'
import MainPage from './components/MainPage.tsx'
import './App.css'

function App() {
  const match = window.location.pathname.match(/^\/factions\/(.+)$/)
  const faction = match ? decodeURIComponent(match[1]) : null

  return faction ? <FactionView faction={faction} /> : <MainPage />
}

export default App
