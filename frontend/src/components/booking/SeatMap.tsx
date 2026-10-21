import type { Seat, SeatMap as SeatMapData, SeatType } from '../../types/seat'
import { formatMoney } from '../../utils/format'
import { SEAT_TYPES } from '../../utils/constants'
import styles from './SeatMap.module.css'

const TYPE_CLASS: Record<SeatType, string> = {
  STANDARD: styles.standard,
  PREFERRED: styles.preferred,
  EXTRA_LEGROOM: styles.extraLegroom,
  BUSINESS: styles.business,
}

interface SeatProps {
  seat: Seat
  /** Initials of the passenger in this booking holding the seat, if any. */
  holder?: string
  /** True for the seat of the passenger currently being seated. */
  isActiveHolder: boolean
  /** Why the current passenger can't take this seat (e.g. exit row rules), if they can't. */
  blockedReason?: string | null
  currency: string
  onSelect: (seat: Seat) => void
}

function SeatButton({ seat, holder, isActiveHolder, blockedReason, currency, onSelect }: SeatProps) {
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
interface SeatMapProps {
  seatMap: SeatMapData
  /** Seat number -> initials of the passenger in this booking sitting there. */
  occupants: Record<string, string>
  activeSeat: string | null
  blockedReasonFor?: (seat: Seat) => string | null
  currency: string
  onSelect: (seat: Seat) => void
}

export default function SeatMap({ seatMap, occupants, activeSeat, blockedReasonFor, currency, onSelect }: SeatMapProps) {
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
            // Walk through the columns; aisle columns ('') show the row number, the rest take the next seat.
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
                  <SeatButton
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

export function SeatLegend({ seatMap, currency }: { seatMap: SeatMapData; currency: string }) {
  const allSeats = seatMap.rows.flatMap((row) => row.seats)
  // Each seat type that exists on this aircraft, listed once.
  const types: SeatType[] = [...new Set(allSeats.map((seat) => seat.type))]
  const priceFor = (type: SeatType) => allSeats.find((seat) => seat.type === type)?.price ?? 0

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
