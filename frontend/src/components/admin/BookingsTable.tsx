import { useCallback, useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { adminApi } from '../../api/adminApi'
import { useAsync } from '../../hooks/useAsync'
import type { BookingStatus } from '../../types/booking'
import { BOOKING_STATUS } from '../../utils/constants'
import { formatDateTime, formatMoney } from '../../utils/format'
import Alert from '../ui/Alert'
import Button from '../ui/Button'
import PageLoader from '../ui/PageLoader'
import { BookingStatusBadge } from '../ui/StatusBadge'
import styles from './AdminTables.module.css'

const PAGE_SIZE = 15

export default function BookingsTable() {
  const [status, setStatus] = useState<BookingStatus | ''>('')
  const [term, setTerm] = useState('')
  const [query, setQuery] = useState('')
  const [page, setPage] = useState(0)

  const loader = useCallback(
    () => adminApi.bookings({ status: (status as BookingStatus) || undefined, q: query || undefined, page, size: PAGE_SIZE }),
    [status, query, page],
  )
  const { data, error, loading } = useAsync(loader, [loader])

  const onSearch = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setPage(0)
    setQuery(term.trim())
  }

  return (
    <section className={styles.section}>
      <div className={styles.toolbar}>
        <h2>Reservations</h2>
        <form className={styles.toolbarControls} onSubmit={onSearch}>
          <select
            className={styles.dateInput}
            value={status}
            onChange={(event) => {
              setStatus(event.target.value as BookingStatus | '')
              setPage(0)
            }}
            aria-label="Filter by status"
          >
            <option value="">All statuses</option>
            {Object.entries(BOOKING_STATUS).map(([value, meta]) => (
              <option key={value} value={value}>
                {meta.label}
              </option>
            ))}
          </select>
          <input
            className={styles.dateInput}
            placeholder="PNR or email"
            value={term}
            onChange={(event) => setTerm(event.target.value)}
            aria-label="Search bookings"
          />
          <Button type="submit" size="sm">
            Search
          </Button>
        </form>
      </div>

      {loading && <PageLoader />}
      {error && <Alert tone="danger">{error.message}</Alert>}
      {data && (
        <>
          <div className={styles.tableWrap}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>PNR</th>
                  <th>Lead passenger</th>
                  <th>Itinerary</th>
                  <th>Pax</th>
                  <th>Total</th>
                  <th>Created</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {data.content.length === 0 && (
                  <tr>
                    <td colSpan={7} className={styles.empty}>
                      No bookings match these filters.
                    </td>
                  </tr>
                )}
                {data.content.map((booking) => (
                  <tr key={booking.pnr}>
                    <td className={styles.strong}>
                      <Link to={`/trips/${booking.pnr}`}>{booking.pnr}</Link>
                    </td>
                    <td>{booking.leadPassenger}</td>
                    <td>{booking.flights.map((flight) => `${flight.flightNumber} ${flight.origin.iataCode}-${flight.destination.iataCode}`).join(', ')}</td>
                    <td>{booking.passengerCount}</td>
                    <td className="tabular">{formatMoney(booking.totalAmount, booking.currency)}</td>
                    <td>{formatDateTime(booking.createdAt)}</td>
                    <td>
                      <BookingStatusBadge status={booking.status} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className={styles.pagination}>
            <span>
              Page {data.page.number + 1} of {Math.max(1, data.page.totalPages)} · {data.page.totalElements} bookings
            </span>
            <div className={styles.toolbarControls}>
              <Button variant="secondary" size="sm" disabled={page === 0} onClick={() => setPage(page - 1)}>
                Previous
              </Button>
              <Button variant="secondary" size="sm" disabled={page + 1 >= data.page.totalPages} onClick={() => setPage(page + 1)}>
                Next
              </Button>
            </div>
          </div>
        </>
      )}
    </section>
  )
}
