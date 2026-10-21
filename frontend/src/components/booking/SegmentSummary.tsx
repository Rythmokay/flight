import type { FlightSummary } from '../../types/flight'
import { formatDate, formatTime } from '../../utils/format'
import styles from './SegmentSummary.module.css'

/** Compact one-flight summary for sidebars. */
interface SegmentSummaryProps {
  label: string
  flight: FlightSummary
  fareName: string
}

export default function SegmentSummary({ label, flight, fareName }: SegmentSummaryProps) {
  return (
    <div className={styles.segment}>
      <div className={styles.header}>
        <span className={styles.label}>{label}</span>
        <span className={styles.date}>{formatDate(flight.departureLocal)}</span>
      </div>
      <div className={styles.route}>
        <div>
          <strong className="tabular">{formatTime(flight.departureLocal)}</strong>
          <span>{flight.origin.city} ({flight.origin.iataCode})</span>
        </div>
        <div className={styles.arrow} aria-hidden>
          →
        </div>
        <div className={styles.end}>
          <strong className="tabular">
            {formatTime(flight.arrivalLocal)}
            {flight.arrivalDayOffset > 0 && <sup>+{flight.arrivalDayOffset}</sup>}
          </strong>
          <span>{flight.destination.city} ({flight.destination.iataCode})</span>
        </div>
      </div>
      <p className={styles.meta}>
        {flight.flightNumber} · {fareName} · {flight.aircraft}
      </p>
    </div>
  )
}
