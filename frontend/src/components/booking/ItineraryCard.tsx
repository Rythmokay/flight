import type { BookingSegment } from '../../types/booking'
import { Briefcase, Luggage } from 'lucide-react'
import { formatDate } from '../../utils/format'
import FlightTimeline from '../flights/FlightTimeline'
import { FlightStatusBadge } from '../ui/StatusBadge'
import styles from './ItineraryCard.module.css'

interface ItineraryCardProps {
  segments: BookingSegment[]
  /** Show the live flight status badge (only useful for ticketed bookings). */
  showStatus?: boolean
}

export default function ItineraryCard({ segments, showStatus = true }: ItineraryCardProps) {
  return (
    <div className={styles.list}>
      {segments.map((segment) => {
        const { flight, rules } = segment
        return (
          <article key={segment.segmentId} className={styles.segment}>
            <header className={styles.header}>
              <div>
                <span className={styles.direction}>{segment.direction === 'OUTBOUND' ? 'Outbound' : 'Return'}</span>
                <h3 className={styles.route}>
                  {flight.origin.city} to {flight.destination.city}
                </h3>
                <span className={styles.date}>{formatDate(flight.departureLocal)}</span>
              </div>
              {showStatus && <FlightStatusBadge status={flight.status} />}
            </header>

            <FlightTimeline flight={flight} />

            <dl className={styles.details}>
              <div>
                <dt>Flight</dt>
                <dd>{flight.flightNumber}</dd>
              </div>
              <div>
                <dt>Aircraft</dt>
                <dd>{flight.aircraft}</dd>
              </div>
              <div>
                <dt>Fare</dt>
                <dd>
                  {segment.fareName} ({segment.bookingClass})
                </dd>
              </div>
              <div>
                <dt>Cabin</dt>
                <dd>{segment.cabin === 'BUSINESS' ? 'Business' : 'Economy'}</dd>
              </div>
            </dl>

            <div className={styles.baggage}>
              <span>
                <Briefcase size={15} aria-hidden /> Cabin {rules.cabinBaggageKg} kg
              </span>
              <span>
                <Luggage size={15} aria-hidden /> Checked {rules.checkedBaggageKg} kg per passenger
              </span>
            </div>
          </article>
        )
      })}
    </div>
  )
}
