import FactionView from './components/FactionView.tsx'
import MainPage from './components/MainPage.tsx'
import './App.css'

function App() {
  const match = window.location.pathname.match(/^\/factions\/([^/]+)(?:\/([^/]+))?$/)
  const faction = match ? decodeURIComponent(match[1]) : null
  const subFaction = match?.[2] ? decodeURIComponent(match[2]) : undefined

  return faction ? <FactionView faction={faction} subFaction={subFaction} /> : <MainPage />
}

export default App
