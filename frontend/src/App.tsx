import { useEffect, useState } from 'react'
import './App.css'

type Unit = { name: string; tier: string }

function tierNumber(tier: string) {
  return Number(tier.replace(/^Tier\s*/i, ''))
}

function App() {
  const match = window.location.pathname.match(/^\/factions\/(.+)$/)
  const faction = match ? decodeURIComponent(match[1]) : null
  const [factions, setFactions] = useState<string[] | null>(null)
  const [units, setUnits] = useState<Unit[] | null>(null)
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    const endpoint = faction
      ? `/api/factions/${encodeURIComponent(faction)}/units`
      : '/api/factions'
    fetch(endpoint)
      .then((response) => {
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        return response.json()
      })
      .then((data) => faction ? setUnits(data) : setFactions(data))
      .catch(() => setFailed(true))
  }, [faction])

  if (faction) {
    return (
      <main>
        <a className="back-link" href="/">← All factions</a>
        <h1>{faction}</h1>
        {failed && <p role="alert">Could not load units for this faction.</p>}
        {!failed && !units && <p>Loading units…</p>}
        {units && (units.length > 0 ? (
          <table>
            <thead><tr><th scope="col">Unit name</th><th scope="col">Tier</th></tr></thead>
            <tbody>{[...units].sort((a, b) => tierNumber(a.tier) - tierNumber(b.tier) || a.name.localeCompare(b.name)).map((unit) => (
              <tr key={unit.name}><td>{unit.name}</td><td>{unit.tier}</td></tr>
            ))}</tbody>
          </table>
        ) : <p>No units found for this faction.</p>)}
      </main>
    )
  }

  return (
    <main>
      <h1>Honorguard</h1>
      <h2>Factions</h2>
      {failed && <p role="alert">Could not reach the server. Is Spring Boot running?</p>}
      {!failed && !factions && <p>Loading…</p>}
      {factions && (
        <ul>
          {factions.map((faction) => (
            <li key={faction}>
              <button className="faction-button" onClick={() => { window.location.href = `/factions/${encodeURIComponent(faction)}` }}>
                {faction}
              </button>
            </li>
          ))}
        </ul>
      )}
    </main>
  )
}

export default App
