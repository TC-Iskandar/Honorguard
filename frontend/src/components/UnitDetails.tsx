import { useEffect, useState } from 'react'

type AttackMode = {
  name: string
  numberOfDice?: number
  dieSize?: number
  modifier?: number
  minRange?: number
  maxRange?: number
  uses?: number
}

type Weapon = { name?: string; modes?: AttackMode[] }
type SummaryAttack = { name: string; dice?: string; baseDice?: string; finalDice?: string; minRange: number; maxRange: number; uses: string }
type AttackTableRow = {
  key: string
  type: 'weapon' | 'attack'
  weaponName: string
  name?: string
  dice?: string
  minRange?: number
  maxRange?: number
  uses?: number | string
}
type SummaryStats = {
  morale: number
  discipline: number
  casualties: number
  skirmishDefense: number
  meleeDefense: number
  chargeDefense?: number
  chargeDefenseBonus?: number
  chargeAttack: string
  chargeMinRange?: number
  chargeMaxRange?: number
}
type SummaryDetails = {
  baseStats: SummaryStats
  finalStats: SummaryStats
  skirmishAttacks: SummaryAttack[]
  meleeAttacks: SummaryAttack[]
  traits: Array<string | { name: string; description?: string }>
}

export type Unit = {
  squadName?: string
  squadType?: string
  unitType?: string
  UnitType?: string
  name?: string
  tier?: string
  faction?: string
  morale?: number
  discipline?: number
  casualties?: number
  skirmishDefense?: number
  meleeDefense?: number
  chargeDefense?: number
  chargeAttackBonus?: number
  chargeMinRange?: number
  chargeMaxRange?: number
  traits?: Array<string | { name: string; description?: string }>
  skirmishWeapons?: Weapon[]
  meleeWeapons?: Weapon[]
  details?: SummaryDetails
}

export function unitTypeName(unit: Unit) {
  return unit.unitType ?? unit.UnitType ?? unit.squadType ?? unit.name ?? 'Unknown unit type'
}

function record(value: unknown): Record<string, unknown> | null {
  return typeof value === 'object' && value !== null && !Array.isArray(value)
    ? value as Record<string, unknown>
    : null
}

function field(source: Record<string, unknown>, ...names: string[]) {
  const wanted = names.map((name) => name.replace(/[^a-z0-9]/gi, '').toLowerCase())
  const entry = Object.entries(source).find(([name]) => wanted.includes(name.replace(/[^a-z0-9]/gi, '').toLowerCase()))
  return entry?.[1]
}

function numberField(source: Record<string, unknown>, ...names: string[]) {
  const value = field(source, ...names)
  return value == null || value === '' ? undefined : Number(value)
}

export function normalizeUnits(payload: unknown): Unit[] {
  const root = record(payload)
  const candidate = root && field(root, 'units', 'squads', 'factionUnits')
  const list = Array.isArray(payload) ? payload : Array.isArray(candidate) ? candidate : []

  return list.map((item) => {
    const source = record(item) ?? {}
    const nested = record(field(source, 'unit', 'squad', 'json')) ?? source
    const legacyDetails = record(field(source, 'details'))
    const baseStats = record(field(legacyDetails ?? {}, 'baseStats'))
    const resolvedType = field(nested, 'squadType', 'unitType', 'UnitType', 'name', 'type')
      ?? field(source, 'squadType', 'unitType', 'UnitType', 'name', 'type')

    return {
      ...nested,
      squadName: String(field(nested, 'squadName', 'name') ?? field(source, 'squadName', 'name') ?? ''),
      squadType: resolvedType == null ? undefined : String(resolvedType),
      tier: String(field(nested, 'tier') ?? field(source, 'tier') ?? ''),
      faction: String(field(nested, 'faction') ?? field(source, 'faction') ?? ''),
      morale: numberField(nested, 'morale') ?? numberField(baseStats ?? {}, 'morale'),
      discipline: numberField(nested, 'discipline') ?? numberField(baseStats ?? {}, 'discipline'),
      casualties: numberField(nested, 'casualties') ?? numberField(baseStats ?? {}, 'casualties'),
      skirmishDefense: numberField(nested, 'skirmishDefense') ?? numberField(baseStats ?? {}, 'skirmishDefense'),
      meleeDefense: numberField(nested, 'meleeDefense') ?? numberField(baseStats ?? {}, 'meleeDefense'),
      chargeDefense: numberField(nested, 'chargeDefense') ?? numberField(baseStats ?? {}, 'chargeDefenseBonus'),
      chargeAttackBonus: numberField(nested, 'chargeAttackBonus', 'chargeAttack'),
      chargeMinRange: numberField(nested, 'chargeMinRange') ?? numberField(baseStats ?? {}, 'chargeMinRange'),
      chargeMaxRange: numberField(nested, 'chargeMaxRange') ?? numberField(baseStats ?? {}, 'chargeMaxRange'),
      traits: (field(nested, 'traits') ?? field(source, 'traits') ?? field(legacyDetails ?? {}, 'traits') ?? []) as Unit['traits'],
      skirmishWeapons: (field(nested, 'skirmishWeapons') ?? []) as Weapon[],
      meleeWeapons: (field(nested, 'meleeWeapons') ?? []) as Weapon[],
      details: legacyDetails as SummaryDetails | undefined,
    } satisfies Unit
  })
}

function dice(numberOfDice: number, dieSize: number, modifier: number) {
  return `${numberOfDice}d${dieSize}${modifier >= 0 ? ' + ' : ' - '}${Math.abs(modifier)}`
}

function Stat({ label, value }: { label: string; value: string | number }) {
  return (
    <div className="unit-stat">
      <dt>{label}</dt>
      <dd>{value}</dd>
    </div>
  )
}

function TraitDescription({ trait }: { trait: string | { name: string; description?: string } }) {
  const name = typeof trait === 'string' ? trait : trait.name
  const initialDescription = typeof trait === 'string' ? undefined : trait.description
  const [description, setDescription] = useState(initialDescription)

  useEffect(() => {
    if (description) return
    let cancelled = false
    fetch(`/api/traits/${encodeURIComponent(name)}`)
      .then((response) => response.ok ? response.text() : '')
      .then((value) => {
        if (!cancelled && value) setDescription(value)
      })
      .catch(() => undefined)
    return () => { cancelled = true }
  }, [description, name])

  return <li><strong>{name}</strong>{description ? `: ${description}` : ''}</li>
}

function AttackTable({ title, weapons, summaryAttacks }: { title: string; weapons: Weapon[]; summaryAttacks?: SummaryAttack[] }) {
  const rows: AttackTableRow[] = summaryAttacks
    ? summaryAttacks.map((attack, index) => ({
        key: `summary-${index}-${attack.name}`,
        type: 'attack',
        weaponName: '',
        name: attack.name,
        dice: attack.dice ?? attack.baseDice ?? attack.finalDice ?? '—',
        minRange: attack.minRange,
        maxRange: attack.maxRange,
        uses: attack.uses,
      }))
    : weapons.flatMap((weapon, weaponIndex) => [
        { key: `weapon-${weaponIndex}`, type: 'weapon' as const, weaponName: weapon.name ?? 'Weapon' },
        ...(weapon.modes ?? []).map((mode, modeIndex) => ({
          key: `weapon-${weaponIndex}-attack-${modeIndex}-${mode.name}`,
          type: 'attack' as const,
          weaponName: '',
          name: mode.name,
          dice: dice(mode.numberOfDice ?? 0, mode.dieSize ?? 0, mode.modifier ?? 0),
          minRange: mode.minRange,
          maxRange: mode.maxRange,
          uses: mode.uses,
        })),
      ])
  return (
    <section className="unit-attack-section">
      <h4>{title}</h4>
      {rows.length === 0 ? <p>No attacks listed.</p> : (
        <div className="unit-attack-table-wrap">
          <table className="unit-attack-table">
            <thead>
              <tr><th>Weapon</th><th>Attack</th><th>Dice</th><th>Range</th><th>Uses</th></tr>
            </thead>
            <tbody>{rows.map((row) => (
              <tr key={row.key} className={row.type === 'weapon' ? 'unit-weapon-row' : undefined}>
                <td>{row.weaponName}</td>
                <td>{row.type === 'weapon' ? '' : row.name}</td>
                <td>{row.type === 'weapon' ? '' : row.dice}</td>
                <td>{row.type === 'weapon' ? '' : `${row.minRange ?? 0}–${row.maxRange ?? 0} ft`}</td>
                <td>{row.type === 'weapon' ? '' : row.uses == null ? 'Unlimited' : typeof row.uses === 'string' ? row.uses : `${row.uses} ${row.uses === 1 ? 'use' : 'uses'}`}</td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      )}
    </section>
  )
}

function UnitDetails({ unit }: { unit: Unit }) {
  const baseStats = unit.details?.baseStats
  const finalStats = unit.details?.finalStats
  const morale = unit.morale ?? baseStats?.morale ?? 0
  const discipline = unit.discipline ?? baseStats?.discipline ?? 0
  const baseCasualties = unit.casualties ?? baseStats?.casualties ?? 0
  const currentCasualties = finalStats?.casualties ?? baseCasualties
  const chargeAttackBonus = unit.chargeAttackBonus ?? 0
  const finalChargeAttack = chargeAttackBonus + morale + discipline
  const baseChargeAttack = unit.chargeAttackBonus ?? baseStats?.chargeAttack ?? '—'
  return (
    <div className="unit-details">
      <div className="unit-stat-columns">
        <section>
          <h3>Base stats</h3>
          <dl className="unit-stat-grid">
            <Stat label="Morale" value={morale} />
            <Stat label="Discipline" value={discipline} />
            <Stat label="Base Casualties" value={`${baseCasualties}/${baseCasualties}`} />
            <Stat label="Base Skirmish defense" value={unit.skirmishDefense ?? baseStats?.skirmishDefense ?? 0} />
            <Stat label="Base Melee defense" value={unit.meleeDefense ?? baseStats?.meleeDefense ?? 0} />
            <Stat label="Base Charge defense bonus" value={unit.chargeDefense ?? baseStats?.chargeDefenseBonus ?? 0} />
            <Stat label="Base Charge attack bonus" value={baseChargeAttack} />
            <Stat label="Charge range" value={`${unit.chargeMinRange ?? baseStats?.chargeMinRange ?? 0}–${unit.chargeMaxRange ?? baseStats?.chargeMaxRange ?? 0} ft`} />
          </dl>
        </section>
        <section>
          <h3>Final stats</h3>
          <dl className="unit-stat-grid">
            <Stat label="Morale" value={finalStats?.morale ?? morale} />
            <Stat label="Discipline" value={finalStats?.discipline ?? discipline} />
            <Stat label="Current Casualties" value={`${currentCasualties}/${baseCasualties}`} />
            <Stat label="Final Skirmish defense" value={finalStats?.skirmishDefense ?? ((unit.skirmishDefense ?? baseStats?.skirmishDefense ?? 0) + discipline)} />
            <Stat label="Final Melee defense" value={finalStats?.meleeDefense ?? ((unit.meleeDefense ?? baseStats?.meleeDefense ?? 0) + morale + discipline)} />
            <Stat label="Final Charge defense" value={finalStats?.chargeDefense ?? (10 + (unit.chargeDefense ?? baseStats?.chargeDefenseBonus ?? 0) + morale + discipline)} />
            <Stat label="Final Charge attack" value={finalStats?.chargeAttack ?? dice(1, 20, finalChargeAttack)} />
          </dl>
        </section>
      </div>

      <AttackTable title="Skirmish attacks" weapons={unit.skirmishWeapons ?? []} summaryAttacks={unit.details?.skirmishAttacks} />
      <AttackTable title="Melee attacks" weapons={unit.meleeWeapons ?? []} summaryAttacks={unit.details?.meleeAttacks} />

      <section className="unit-traits">
        <h4>Traits</h4>
        {(unit.traits ?? []).length === 0 ? <p>No traits.</p> : (
          <ul>{(unit.traits ?? []).map((trait) => {
            const name = typeof trait === 'string' ? trait : trait.name
            return <TraitDescription key={name} trait={trait} />
          })}</ul>
        )}
      </section>
    </div>
  )
}

export default UnitDetails
