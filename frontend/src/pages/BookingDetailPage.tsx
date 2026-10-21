import { useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { Armchair, Ban, CalendarCheck, CreditCard, Printer, Ticket } from 'lucide-react'
import PageHeader from '../components/layout/PageHeader'
import CancelBookingDialog from '../components/booking/CancelBookingDialog'
import HoldTimer from '../components/booking/HoldTimer'
import ItineraryCard from '../components/booking/ItineraryCard'
import PassengerTable from '../components/booking/PassengerTable'
import PriceLines from '../components/booking/PriceLines'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import Card from '../components/ui/Card'
import EmptyState from '../components/ui/EmptyState'
import PageLoader from '../components/ui/PageLoader'
import { BookingStatusBadge } from '../components/ui/StatusBadge'
import { useBooking } from '../hooks/useBooking'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { formatDateTime, formatMoney } from '../utils/format'
import { manageSession } from '../utils/manageSession'
import styles from './BookingDetailPage.module.css'

export default function BookingDetailPage() {
  const { pnr = '' } = useParams()
  useDocumentTitle(`Booking ${pnr}`)
  const navigate = useNavigate()
  const { booking, setBooking, error, loading, lastName, reload } = useBooking(pnr)
  const [cancelOpen, setCancelOpen] = useState(false)

  if (loading) return <PageLoader />
  if (error || !booking) {
    return (
      <div className="container">
        <EmptyState
          icon={Ticket}
          title="We couldn't open this booking"
          description={error?.message}
          action={<Button to="/manage-booking">Find a booking</Button>}
        />
      </div>
    )
  }

  const { actions } = booking
  const goToCheckIn = () => {
    const name = lastName || booking.passengers[0].lastName
    manageSession.remember(pnr, name)
    navigate('/check-in', { state: { pnr, lastName: name } })
  }

  return (
    <>
      <PageHeader eyebrow="Manage booking" title={`Booking ${booking.pnr}`} description={`Booked on ${formatDateTime(booking.createdAt)}`}>
        <BookingStatusBadge status={booking.status} />
      </PageHeader>

      <div className={`container ${styles.page}`}>
        {booking.status === 'HELD' && (
          <Alert
            tone="warning"
            title="Payment pending"
            action={
              <Button size="sm" icon={CreditCard} to={`/booking/${pnr}/payment`}>
                Pay now
              </Button>
            }
          >
            Your seats are reserved but not ticketed. <HoldTimer expiresAt={booking.holdExpiresAt} onExpire={reload} />
          </Alert>
        )}
        {booking.status === 'CANCELLED' && (
          <Alert tone="info" title="This booking has been cancelled">
            Cancelled on {formatDateTime(booking.cancelledAt)}.
            {Number(booking.refundAmount) > 0 &&
              ` A refund of ${formatMoney(booking.refundAmount, booking.currency)} has been issued to your original payment method.`}
          </Alert>
        )}
        {booking.status === 'EXPIRED' && (
          <Alert tone="info" title="This reservation has expired">
            It was not paid for within the hold period and the seats have been released.
          </Alert>
        )}

        {(actions.canCheckIn || actions.canSelectSeats || actions.canCancel) && (
          <div className={`${styles.actions} no-print`}>
            {actions.canCheckIn && (
              <Button icon={CalendarCheck} onClick={goToCheckIn}>
                Check in online
              </Button>
            )}
            {actions.canSelectSeats && booking.status === 'CONFIRMED' && (
              <Button variant="secondary" icon={Armchair} to={`/booking/${pnr}/seats`}>
                Change seats
              </Button>
            )}
            {booking.status === 'CONFIRMED' && (
              <Button variant="secondary" icon={Printer} onClick={() => window.print()}>
                Print itinerary
              </Button>
            )}
            {actions.canCancel && (
              <Button variant="ghost" icon={Ban} onClick={() => setCancelOpen(true)} className={styles.cancel}>
                {booking.status === 'HELD' ? 'Cancel reservation' : 'Cancel booking'}
              </Button>
            )}
          </div>
        )}

        <div className={styles.grid}>
          <div className={styles.main}>
            <h2 className={styles.sectionTitle}>Flights</h2>
            <ItineraryCard segments={booking.segments} showStatus={booking.status === 'CONFIRMED'} />
            <h2 className={styles.sectionTitle}>Passengers</h2>
            <PassengerTable booking={booking} />
          </div>
          <aside className={styles.aside}>
            <Card title="Fare summary">
              <PriceLines
                currency={booking.currency}
                lines={[
                  { label: 'Base fare', amount: booking.baseFareTotal, always: true },
                  { label: 'Taxes, fees and charges', amount: booking.taxTotal, always: true },
                  { label: 'Seat selection', amount: booking.seatChargeTotal },
                ]}
                total={booking.totalAmount}
                totalLabel={booking.status === 'HELD' ? 'Total to pay' : 'Total'}
              />
              {booking.payment && (
                <p className={styles.paymentNote}>
                  Paid by {booking.payment.instrument} · Ref {booking.payment.transactionReference}
                </p>
              )}
            </Card>
            <Card title="Contact details">
              <p className={styles.contact}>
                {booking.contact.email}
                <br />
                {booking.contact.phoneCountryCode} {booking.contact.phoneNumber}
              </p>
            </Card>
            {booking.milesEarned > 0 && booking.status === 'CONFIRMED' && (
              <Card title="Rythm Miles">
                <p className={styles.contact}>{booking.milesEarned.toLocaleString('en-IN')} miles earned on this booking.</p>
              </Card>
            )}
          </aside>
        </div>
      </div>

      <CancelBookingDialog
        open={cancelOpen}
        booking={booking}
        lastName={lastName}
        onClose={() => setCancelOpen(false)}
        onCancelled={(updated) => {
          setBooking(updated)
          setCancelOpen(false)
        }}
      />
    </>
  )
}
