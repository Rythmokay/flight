import { useState } from 'react'
import { Navigate, useNavigate, useParams } from 'react-router-dom'
import { CreditCard } from 'lucide-react'
import { bookingApi } from '../api/bookingApi'
import BookingStepper from '../components/layout/BookingStepper'
import SplitLayout from '../components/layout/SplitLayout'
import BookingSummary from '../components/booking/BookingSummary'
import HoldTimer from '../components/booking/HoldTimer'
import PaymentForm from '../components/booking/PaymentForm'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import Card from '../components/ui/Card'
import EmptyState from '../components/ui/EmptyState'
import PageLoader from '../components/ui/PageLoader'
import { useBookingFlow } from '../context/BookingFlowContext'
import { useBooking } from '../hooks/useBooking'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { parseApiError } from '../utils/errors'
import { formatMoney, passengerName } from '../utils/format'
import styles from './PaymentPage.module.css'

export default function PaymentPage() {
  useDocumentTitle('Payment')
  const { pnr } = useParams()
  const navigate = useNavigate()
  const { reset } = useBookingFlow()
  const { booking, error, loading, lastName } = useBooking(pnr)
  const [submitting, setSubmitting] = useState(false)
  const [paymentError, setPaymentError] = useState(null)
  const [fieldErrors, setFieldErrors] = useState({})
  const [expired, setExpired] = useState(false)

  if (loading) return <PageLoader />
  if (error) {
    return (
      <div className="container">
        <EmptyState icon={CreditCard} title="Booking not available" description={error.message} action={<Button to="/">Search flights</Button>} />
      </div>
    )
  }
  if (booking.status === 'CONFIRMED') return <Navigate to={`/booking/${pnr}/confirmation`} replace />
  if (!booking.actions.canPay || expired) {
    return (
      <div className="container">
        <EmptyState
          icon={CreditCard}
          title="This reservation can no longer be paid for"
          description="Seats are held for 20 minutes. The hold on this booking has lapsed and the seats have been released."
          action={<Button to="/">Start a new search</Button>}
        />
      </div>
    )
  }

  const pay = async (payment) => {
    setSubmitting(true)
    setPaymentError(null)
    setFieldErrors({})
    try {
      const result = await bookingApi.pay(pnr, payment, lastName)
      if (result.approved) {
        reset()
        navigate(`/booking/${pnr}/confirmation`, { replace: true })
      } else {
        setPaymentError(result.message || 'Your payment was declined. Please try another payment method.')
      }
    } catch (e) {
      const parsed = parseApiError(e)
      setPaymentError(parsed.message)
      setFieldErrors(parsed.fieldErrors)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <>
      <BookingStepper current="Payment" />
      <SplitLayout aside={<BookingSummary booking={booking} title="Price summary" />}>
        <header className={styles.header}>
          <div>
            <h1 className={styles.title}>Review and pay</h1>
            <p className={styles.subtitle}>Your e-tickets are issued as soon as payment is confirmed.</p>
          </div>
          <HoldTimer expiresAt={booking.holdExpiresAt} onExpire={() => setExpired(true)} />
        </header>

        <Card title="Travellers" subtitle="Check that names match passports or photo ID. Name changes are not permitted after ticketing.">
          <ul className={styles.travellers}>
            {booking.passengers.map((p) => (
              <li key={p.id}>
                <strong>{passengerName(p)}</strong>
                <span>
                  {p.type === 'ADT' ? 'Adult' : p.type === 'CHD' ? 'Child' : 'Infant, on lap'}
                  {p.type !== 'INF' &&
                    booking.segments.map((s) => {
                      const seat = p.coupons.find((c) => c.segmentId === s.segmentId)?.seatNumber
                      return ` · ${s.flight.origin.iataCode}-${s.flight.destination.iataCode} ${seat ? `seat ${seat}` : 'seat at check-in'}`
                    })}
                </span>
              </li>
            ))}
          </ul>
        </Card>

        <Card title="Payment method">
          {paymentError && (
            <Alert tone="danger" title="Payment not completed" className={styles.alert}>
              {paymentError}
            </Alert>
          )}
          <Alert tone="info" title="Sandbox payments" className={styles.alert}>
            Use card 4111 1111 1111 1111 with any future expiry and CVV. Cards ending 0002 are declined; UPI ID failure@upi
            fails.
          </Alert>
          <PaymentForm
            amount={booking.totalAmount}
            currency={booking.currency}
            submitting={submitting}
            serverErrors={fieldErrors}
            onSubmit={pay}
          />
        </Card>

        <p className={styles.totalNote}>
          You will be charged {formatMoney(booking.totalAmount, booking.currency)} for booking {booking.pnr}.
        </p>
      </SplitLayout>
    </>
  )
}
