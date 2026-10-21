import { formatMoney } from '../../utils/format'
import { SEAT_TYPES } from '../../utils/constants'
import styles from './SeatMap.module.css'

const TYPE_CLASS = {
  STANDARD: styles.standard,
  PREFERRED: styles.preferred,
  EXTRA_LEGROOM: styles.extraLegroom,
  BUSINESS: styles.business,
}

function Seat({ seat, holder, isActiveHolder, blockedReason, currency, onSelect }) {
  const taken = !seat.available
  const selectable = !taken && !blockedReason
  const price = Number(seat.price)
  const label = [
    `Seat ${seat.seatNumber}`,
    SEAT_TYPES[seat.type].label,
    seat.position.toLowerCase(),
    taken ? 'unavailable' : price > 0 ? formatMoney(price, currency) : 'included',
    holder ? `selected for ${holder}` : '',
  ]
    .filter(Boolean)
    .join(', ')

  return (
    <button
      type="button"
      className={[
        styles.seat,
        TYPE_CLASS[seat.type],
        taken && styles.taken,
        holder && styles.assigned,
        isActiveHolder && styles.activeAssigned,
        blockedReason && !taken && !holder && styles.blocked,
      ]
        .filter(Boolean)
        .join(' ')}
      disabled={!selectable && !holder}
      onClick={() => selectable && onSelect(seat)}
      aria-label={label}
      title={blockedReason && !taken ? blockedReason : label}
    >
      {holder ? holder : taken ? '' : seat.letter}
    </button>
  )
}

/**
 * Interactive cabin plan. `occupants` maps seat number to the initials of the passenger in this
 * booking holding it; `blockedReasonFor(seat)` lets the page prevent ineligible choices (e.g. exit rows).
 */
export default function SeatMap({ seatMap, occupants, activeSeat, blockedReasonFor, currency, onSelect }) {
  const { columns, rows } = seatMap

  return (
    <div className={styles.wrapper}>
      <div className={styles.fuselage}>
        <div className={styles.nose}>
          <span>{seatMap.cabin === 'BUSINESS' ? 'Business cabin' : 'Economy cabin'}</span>
          <span className={styles.front}>Front of aircraft</span>
        </div>

        <div className={styles.grid} style={{ gridTemplateColumns: `32px repeat(${columns.length}, auto) 32px` }}>
          <span />
          {columns.map((letter, i) => (
            <span key={`h-${i}`} className={letter ? styles.columnLabel : styles.aisle}>
              {letter}
            </span>
          ))}
          <span />

          {rows.map((row) => {
            let seatIndex = 0
            return [
              <span key={`l-${row.row}`} className={styles.exit}>
                {row.exitRow ? 'EXIT' : ''}
              </span>,
              ...columns.map((letter, i) => {
                if (!letter) {
                  return (
                    <span key={`${row.row}-a${i}`} className={`${styles.aisle} ${styles.rowNumber}`}>
                      {row.row}
                    </span>
                  )
                }
                const seat = row.seats[seatIndex++]
                return (
                  <Seat
                    key={seat.seatNumber}
                    seat={seat}
                    holder={occupants[seat.seatNumber]}
                    isActiveHolder={activeSeat === seat.seatNumber}
                    blockedReason={blockedReasonFor?.(seat)}
                    currency={currency}
                    onSelect={onSelect}
                  />
                )
              }),
              <span key={`r-${row.row}`} className={styles.exit}>
                {row.exitRow ? 'EXIT' : ''}
              </span>,
            ]
          })}
        </div>
      </div>
    </div>
  )
}

export function SeatLegend({ seatMap, currency }) {
  const types = [...new Set(seatMap.rows.flatMap((r) => r.seats.map((s) => s.type)))]
  const priceFor = (type) => {
    const seat = seatMap.rows.flatMap((r) => r.seats).find((s) => s.type === type)
    return Number(seat?.price || 0)
  }

  return (
    <ul className={styles.legend}>
      {types.map((type) => (
        <li key={type}>
          <span className={`${styles.swatch} ${TYPE_CLASS[type]}`} />
          <span>
            <strong>{SEAT_TYPES[type].label}</strong>
            <small>
              {SEAT_TYPES[type].description} · {priceFor(type) > 0 ? formatMoney(priceFor(type), currency) : 'Included'}
            </small>
          </span>
        </li>
      ))}
      <li>
        <span className={`${styles.swatch} ${styles.taken}`} />
        <span>
          <strong>Unavailable</strong>
        </span>
      </li>
      <li>
        <span className={`${styles.swatch} ${styles.assigned}`} />
        <span>
          <strong>Your selection</strong>
        </span>
      </li>
    </ul>
  )
}
