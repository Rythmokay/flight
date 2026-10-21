import type { FlightSummary } from '../../types/flight'
import { formatDuration, formatTime } from '../../utils/format'
import styles from './FlightTimeline.module.css'

interface FlightTimelineProps {
  flight: FlightSummary
  size?: 'sm' | 'md' | 'lg'
}

/** Departure → arrival visual used in results, itineraries and boarding passes. */
export default function FlightTimeline({ flight, size = 'md' }: FlightTimelineProps) {
  return (
    <div className={`${styles.timeline} ${styles[size]}`}>
      <div className={styles.point}>
        <span className={`${styles.time} tabular`}>{formatTime(flight.departureLocal)}</span>
        <span className={styles.code}>{flight.origin.iataCode}</span>
        {flight.departureTerminal && <span className={styles.terminal}>Terminal {flight.departureTerminal}</span>}
      </div>

      <div className={styles.track}>
        <span className={styles.duration}>{formatDuration(flight.durationMinutes)}</span>
        <span className={styles.line} aria-hidden>
          <span className={styles.dot} />
          <span className={styles.dot} />
        </span>
        <span className={styles.stops}>Non-stop</span>
      </div>

      <div className={`${styles.point} ${styles.arrival}`}>
        <span className={`${styles.time} tabular`}>
          {formatTime(flight.arrivalLocal)}
          {flight.arrivalDayOffset > 0 && (
            <sup className={styles.dayOffset} title="Arrives the next day">
              +{flight.arrivalDayOffset}
            </sup>
          )}
        </span>
        <span className={styles.code}>{flight.destination.iataCode}</span>
        {flight.arrivalTerminal && <span className={styles.terminal}>Terminal {flight.arrivalTerminal}</span>}
      </div>
    </div>
  )
}
