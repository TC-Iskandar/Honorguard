import { useEffect, useState } from 'react'

type Unit = { name: string; tier: string }

function tierNumber(tier: string) {
  return Number(tier.replace(/^Tier\s*/i, ''))
}

function FactionView({ faction, subFaction }: { faction: string; subFaction?: string }) {
  const [units, setUnits] = useState<Unit[] | null>(null)
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    const rosterPath = subFaction
      ? `/subfactions/${encodeURIComponent(subFaction)}/units`
      : '/units'
    fetch(`/api/factions/${encodeURIComponent(faction)}${rosterPath}`)
      .then((response) => {
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        return response.json()
      })
      .then(setUnits)
      .catch(() => setFailed(true))
  }, [faction, subFaction])

  return (
    <main>
      <a className="back-link" href="/">← All factions</a>
      <h1>{faction}{subFaction ? ` — ${subFaction}` : ''}</h1>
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

export default FactionView
