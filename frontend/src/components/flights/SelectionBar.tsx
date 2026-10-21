import { ArrowRight } from 'lucide-react'
import { formatMoney, formatShortDate, formatTime } from '../../utils/format'
import type { FareSelection } from '../../types/flight'
import Button from '../ui/Button'
import styles from './SelectionBar.module.css'

function Leg({ label, selection }: { label: string; selection: FareSelection | null }) {
  if (!selection) {
    return (
      <div className={styles.leg}>
        <span className={styles.legLabel}>{label}</span>
        <span className={styles.pending}>Not selected</span>
      </div>
    )
  }
  const { flight, fare } = selection
  return (
    <div className={styles.leg}>
      <span className={styles.legLabel}>{label}</span>
      <span className={styles.legDetail}>
        {flight.flightNumber} · {flight.origin.iataCode} {formatTime(flight.departureLocal)} → {flight.destination.iataCode}{' '}
        {formatTime(flight.arrivalLocal)} · {formatShortDate(flight.departureLocal)}
      </span>
      <span className={styles.fare}>{fare.displayName}</span>
    </div>
  )
}

interface SelectionBarProps {
  roundTrip: boolean
  outbound: FareSelection | null
  inbound: FareSelection | null
  currency?: string
  /** True once every required flight has a fare selected. */
  ready: boolean
  onContinue: () => void
}

/** Sticky bar at the bottom of the results page showing the chosen flights and total price. */
export default function SelectionBar({ roundTrip, outbound, inbound, currency, onContinue, ready }: SelectionBarProps) {
  const total = (outbound?.fare.totalForAllPassengers || 0) + (inbound?.fare.totalForAllPassengers || 0)
  if (!outbound) return null

  return (
    <div className={styles.bar}>
      <div className={`container ${styles.inner}`}>
        <div className={styles.legs}>
          <Leg label="Outbound" selection={outbound} />
          {roundTrip && <Leg label="Return" selection={inbound} />}
        </div>
        <div className={styles.total}>
          <span className={styles.totalLabel}>Total for all passengers</span>
          <span className={`${styles.totalAmount} tabular`}>{formatMoney(total, currency)}</span>
        </div>
        <Button size="lg" iconRight={ArrowRight} onClick={onContinue} disabled={!ready}>
          Continue
        </Button>
      </div>
    </div>
  )
}
