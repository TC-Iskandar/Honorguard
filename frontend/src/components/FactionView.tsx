import { Fragment, useEffect, useState } from 'react'
import UnitDetails, { normalizeUnits, type Unit, unitTypeName } from './UnitDetails.tsx'

function tierNumber(tier: string | undefined) {
  const value = Number((tier ?? '').replace(/^Tier\s*/i, ''))
  return Number.isNaN(value) ? Number.MAX_SAFE_INTEGER : value
}

function FactionView({ faction, subFaction }: { faction: string; subFaction?: string }) {
  const [units, setUnits] = useState<Unit[] | null>(null)
  const [failed, setFailed] = useState(false)
  const [expandedUnits, setExpandedUnits] = useState<Set<string>>(() => new Set())

  useEffect(() => {
    const rosterPath = subFaction
      ? `/subfactions/${encodeURIComponent(subFaction)}/units`
      : '/units'
    fetch(`/api/factions/${encodeURIComponent(faction)}${rosterPath}`)
      .then((response) => {
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        return response.json()
      })
      .then((data: unknown) => setUnits(normalizeUnits(data)))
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
          <thead><tr><th scope="col" aria-label="Expand unit details"></th><th scope="col">Unit Type</th><th scope="col">Tier</th></tr></thead>
          <tbody>{[...units].sort((a, b) => tierNumber(a.tier) - tierNumber(b.tier) || unitTypeName(a).localeCompare(unitTypeName(b))).map((unit) => {
            const unitType = unitTypeName(unit)
            const unitKey = `${unitType}-${unit.squadName ?? ''}`
            const isExpanded = expandedUnits.has(unitKey)
            const detailsId = `unit-details-${encodeURIComponent(unitKey).replaceAll('%', '-')}`
            return (
              <Fragment key={unitKey}>
                <tr>
                  <td>
                    <button
                      className="unit-details-toggle"
                      type="button"
                      aria-expanded={isExpanded}
                      aria-controls={detailsId}
                      aria-label={`${isExpanded ? 'Hide' : 'Show'} ${unitType} details`}
                      onClick={() => setExpandedUnits((current) => {
                        const next = new Set(current)
                        if (next.has(unitKey)) next.delete(unitKey)
                        else next.add(unitKey)
                        return next
                      })}
                    >
                      {isExpanded ? '−' : '+'}
                    </button>
                  </td>
                  <td>{unitType}</td>
                  <td>{unit.tier ?? '—'}</td>
                </tr>
                {isExpanded && (
                  <tr key={`${unitKey}-details`}>
                    <td className="unit-details-cell" colSpan={3} id={detailsId}>
                      <UnitDetails unit={unit} />
                    </td>
                  </tr>
                )}
              </Fragment>
            )
          })}</tbody>
        </table>
      ) : <p>No units found for this faction.</p>)}
    </main>
  )
}

export default FactionView
