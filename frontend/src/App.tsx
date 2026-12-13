import { useEffect, useState } from 'react'
import './App.css'

function App() {
  const [factions, setFactions] = useState<string[] | null>(null)
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    fetch('/api/factions')
      .then((response) => {
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        return response.json()
      })
      .then(setFactions)
      .catch(() => setFailed(true))
  }, [])

  return (
    <main>
      <h1>Honorguard</h1>
      <h2>Factions</h2>
      {failed && <p role="alert">Could not reach the server. Is Spring Boot running?</p>}
      {!failed && !factions && <p>Loading…</p>}
      {factions && (
        <ul>
          {factions.map((faction) => (
            <li key={faction}>{faction}</li>
          ))}
        </ul>
      )}
    </main>
  )
}

export default App
