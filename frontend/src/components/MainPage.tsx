import { useEffect, useState } from 'react'

function MainPage() {
  const [factions, setFactions] = useState<string[] | null>(null)
  const [subFactionsByFaction, setSubFactionsByFaction] = useState<Record<string, string[]>>({})
  const [expandedFactions, setExpandedFactions] = useState<Set<string>>(() => new Set())
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    fetch('/api/factions')
      .then((response) => {
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        return response.json()
      })
      .then(async (names: string[]) => {
        setFactions(names)
        const entries = await Promise.all(names.map(async (faction) => {
          const response = await fetch(`/api/factions/${encodeURIComponent(faction)}/subfactions`)
          if (!response.ok) throw new Error(`HTTP ${response.status}`)
          return [faction, await response.json() as string[]] as const
        }))
        setSubFactionsByFaction(Object.fromEntries(entries))
      })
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
            <li key={faction}>
              <div className="faction-row">
                <button
                    className="faction-button"
                    onClick={() => {
                      if (faction === 'Kal Edar' || faction === 'Val DeLaure') {
                        setExpandedFactions((current) => new Set(current).add(faction))
                      } else {
                        window.location.href = `/factions/${encodeURIComponent(faction)}`
                      }
                    }}
                  >
                    {faction}
                  </button>
                {(subFactionsByFaction[faction]?.length ?? 0) > 0 && <button
                  className="expand-button"
                  aria-label={`${expandedFactions.has(faction) ? 'Hide' : 'Show'} ${faction} subfactions`}
                  aria-expanded={expandedFactions.has(faction)}
                  onClick={() => setExpandedFactions((current) => {
                    const next = new Set(current)
                    if (next.has(faction)) next.delete(faction)
                    else next.add(faction)
                    return next
                  })}
                >{expandedFactions.has(faction) ? '−' : '+'}</button>}
              </div>
              {expandedFactions.has(faction) && <ul className="subfaction-list">
                <li><button onClick={() => { window.location.href = `/factions/${encodeURIComponent(faction)}` }}>{faction}</button></li>
                {subFactionsByFaction[faction].map((subFaction) => (
                  <li key={subFaction}><button onClick={() => { window.location.href = `/factions/${encodeURIComponent(faction)}/${encodeURIComponent(subFaction)}` }}>{subFaction}</button></li>
                ))}
              </ul>}
            </li>
          ))}
        </ul>
      )}
    </main>
  )
}

export default MainPage
