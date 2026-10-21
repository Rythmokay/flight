import { useParams } from 'react-router-dom'
import { CircleCheck, Printer, Ticket } from 'lucide-react'
import BookingStepper from '../components/layout/BookingStepper'
import ItineraryCard from '../components/booking/ItineraryCard'
import PassengerTable from '../components/booking/PassengerTable'
import PriceLines from '../components/booking/PriceLines'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import Card from '../components/ui/Card'
import EmptyState from '../components/ui/EmptyState'
import PageLoader from '../components/ui/PageLoader'
import { useBooking } from '../hooks/useBooking'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { formatDateTime } from '../utils/format'
import styles from './ConfirmationPage.module.css'

export default function ConfirmationPage() {
  useDocumentTitle('Booking confirmed')
  const { pnr = '' } = useParams()
  const { booking, error, loading } = useBooking(pnr)

  if (loading) return <PageLoader />
  if (error || !booking || booking.status !== 'CONFIRMED') {
    return (
      <div className="container">
        <EmptyState
          icon={Ticket}
          title="Confirmation not available"
          description={error?.message || 'This booking has not been ticketed.'}
          action={<Button to={`/trips/${pnr}`}>View booking</Button>}
        />
      </div>
    )
  }

  return (
    <>
      <BookingStepper current="Confirmation" />
      <div className={`container ${styles.page}`}>
        <section className={styles.hero}>
          <CircleCheck size={40} className={styles.icon} aria-hidden />
          <div>
            <h1>Your booking is confirmed</h1>
            <p>
              E-tickets have been issued. Use your booking reference and last name to manage this booking or check in online.
            </p>
          </div>
          <div className={styles.pnr}>
            <span>Booking reference (PNR)</span>
            <strong>{booking.pnr}</strong>
          </div>
        </section>

        {booking.milesEarned > 0 && (
          <Alert tone="success" title={`${booking.milesEarned.toLocaleString('en-IN')} Rythm Miles credited`}>
            Miles for this trip have been added to your account.
          </Alert>
        )}

        <div className={styles.grid}>
          <div className={styles.main}>
            <h2 className={styles.sectionTitle}>Itinerary</h2>
            <ItineraryCard segments={booking.segments} />
            <h2 className={styles.sectionTitle}>Passengers and e-tickets</h2>
            <PassengerTable booking={booking} />
          </div>

          <aside className={styles.aside}>
            <Card title="Payment receipt">
              <PriceLines
                currency={booking.currency}
                lines={[
                  { label: 'Base fare', amount: booking.baseFareTotal, always: true },
                  { label: 'Taxes, fees and charges', amount: booking.taxTotal, always: true },
                  { label: 'Seat selection', amount: booking.seatChargeTotal },
                ]}
                total={booking.totalAmount}
                totalLabel="Total paid"
              />
              {booking.payment && (
                <dl className={styles.payment}>
                  <div>
                    <dt>Paid with</dt>
                    <dd>{booking.payment.instrument}</dd>
                  </div>
                  <div>
                    <dt>Transaction</dt>
                    <dd className="tabular">{booking.payment.transactionReference}</dd>
                  </div>
                  <div>
                    <dt>Date</dt>
                    <dd>{formatDateTime(booking.payment.paidAt)}</dd>
                  </div>
                </dl>
              )}
            </Card>

            <Card title="What's next">
              <ol className={styles.next}>
                <li>Online check-in opens 48 hours before departure.</li>
                <li>Arrive at the airport at least 2 hours (domestic) or 3 hours (international) before departure.</li>
                <li>Bag drop closes 60 minutes before departure.</li>
              </ol>
              <div className={`${styles.buttons} no-print`}>
                <Button to={`/trips/${booking.pnr}`} fullWidth>
                  Manage booking
                </Button>
                <Button variant="secondary" icon={Printer} fullWidth onClick={() => window.print()}>
                  Print itinerary
                </Button>
              </div>
            </Card>
          </aside>
        </div>
      </div>
    </>
  )
}
