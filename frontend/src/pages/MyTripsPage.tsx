import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { ArrowRight, Plane } from 'lucide-react'
import { bookingApi } from '../api/bookingApi'
import PageHeader from '../components/layout/PageHeader'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import EmptyState from '../components/ui/EmptyState'
import PageLoader from '../components/ui/PageLoader'
import { BookingStatusBadge } from '../components/ui/StatusBadge'
import { useAsync } from '../hooks/useAsync'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import type { BookingListItem } from '../types/booking'
import { formatDate, formatMoney, formatTime, pluralize } from '../utils/format'
import styles from './MyTripsPage.module.css'

type TripGroup = 'upcoming' | 'past' | 'cancelled'

const TABS: { key: TripGroup; label: string }[] = [
  { key: 'upcoming', label: 'Upcoming' },
  { key: 'past', label: 'Past' },
  { key: 'cancelled', label: 'Cancelled and expired' },
]

/** Puts a trip in the right tab: cancelled/expired, already flown, or still to come. */
function classify(trip: BookingListItem): TripGroup {
  if (trip.status === 'CANCELLED' || trip.status === 'EXPIRED') return 'cancelled'
  const lastFlight = trip.flights[trip.flights.length - 1]
  return new Date(lastFlight.arrivalUtc) < new Date() ? 'past' : 'upcoming'
}

export default function MyTripsPage() {
  useDocumentTitle('My trips')
  const { data: trips, error, loading } = useAsync(() => bookingApi.mine(), [])
  const [tab, setTab] = useState<TripGroup>('upcoming')

  const grouped = useMemo(() => {
    const groups: Record<TripGroup, BookingListItem[]> = { upcoming: [], past: [], cancelled: [] }
    for (const trip of trips ?? []) {
      groups[classify(trip)].push(trip)
    }
    // Soonest trip first.
    groups.upcoming.sort((a, b) => a.flights[0].departureUtc.localeCompare(b.flights[0].departureUtc))
    return groups
  }, [trips])

  return (
    <>
      <PageHeader eyebrow="Your account" title="My trips" description="All bookings made while signed in to your Rythm Miles account.">
        <Button variant="accent" to="/">
          Book a new trip
        </Button>
      </PageHeader>
      <div className={`container ${styles.page}`}>
        <div className={styles.tabs} role="tablist">
          {TABS.map(({ key, label }) => (
            <button
              key={key}
              type="button"
              role="tab"
              aria-selected={tab === key}
              className={`${styles.tab} ${tab === key ? styles.tabActive : ''}`}
              onClick={() => setTab(key)}
            >
              {label}
              {trips && <span className={styles.count}>{grouped[key].length}</span>}
            </button>
          ))}
        </div>

        {loading && <PageLoader />}
        {error && <Alert tone="danger">{error.message}</Alert>}

        {trips && grouped[tab].length === 0 && (
          <EmptyState
            icon={Plane}
            title={tab === 'upcoming' ? 'No upcoming trips' : 'Nothing here yet'}
            description={
              tab === 'upcoming'
                ? 'When you book while signed in, your trips will appear here.'
                : 'Trips will appear here once they are completed or cancelled.'
            }
            action={
              tab === 'upcoming' && (
                <div className={styles.emptyActions}>
                  <Button to="/">Search flights</Button>
                  <Button variant="secondary" to="/manage-booking">
                    Find a booking by reference
                  </Button>
                </div>
              )
            }
          />
        )}

        <div className={styles.list}>
          {trips &&
            grouped[tab].map((trip) => {
              const first = trip.flights[0]
              return (
                <Link key={trip.pnr} to={`/trips/${trip.pnr}`} className={styles.trip}>
                  <div className={styles.tripMain}>
                    <div className={styles.tripHeader}>
                      <h2>
                        {first.origin.city} to {first.destination.city}
                      </h2>
                      <BookingStatusBadge status={trip.status} />
                    </div>
                    <ul className={styles.legs}>
                      {trip.flights.map((flight) => (
                        <li key={flight.flightId}>
                          <span className={styles.legDate}>{formatDate(flight.departureLocal)}</span>
                          <span className="tabular">
                            {flight.origin.iataCode} {formatTime(flight.departureLocal)} → {flight.destination.iataCode} {formatTime(flight.arrivalLocal)}
                          </span>
                          <span className={styles.legFlight}>{flight.flightNumber}</span>
                        </li>
                      ))}
                    </ul>
                  </div>
                  <div className={styles.tripMeta}>
                    <span className={styles.pnrLabel}>Booking reference</span>
                    <strong className={styles.pnr}>{trip.pnr}</strong>
                    <span>
                      {pluralize(trip.passengerCount, 'passenger')} · {formatMoney(trip.totalAmount, trip.currency)}
                    </span>
                  </div>
                  <ArrowRight size={20} className={styles.arrow} aria-hidden />
                </Link>
              )
            })}
        </div>
      </div>
    </>
  )
}
