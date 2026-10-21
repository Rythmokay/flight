import { useEffect, useState } from 'react'
import { bookingApi } from '../../api/bookingApi'
import { parseApiError } from '../../utils/errors'
import Alert from '../ui/Alert'
import Button from '../ui/Button'
import Modal from '../ui/Modal'
import Spinner from '../ui/Spinner'
import type { Booking, CancellationQuote } from '../../types/booking'
import PriceLines from './PriceLines'
import styles from './CancelBookingDialog.module.css'

interface CancelBookingDialogProps {
  open: boolean
  booking: Booking
  /** Needed when a guest (not signed in) manages the booking. */
  lastName?: string
  onClose: () => void
  onCancelled: (updated: Booking) => void
}

/** Shows the refund the customer will get, and cancels the booking when they confirm. */
export default function CancelBookingDialog({ open, booking, lastName, onClose, onCancelled }: CancelBookingDialogProps) {
  const [quote, setQuote] = useState<CancellationQuote | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    if (!open) return
    setQuote(null)
    setError(null)
    bookingApi
      .cancellationQuote(booking.pnr, lastName)
      .then(setQuote)
      .catch((err: unknown) => setError(parseApiError(err).message))
  }, [open, booking.pnr, lastName])

  const confirm = async () => {
    setSubmitting(true)
    setError(null)
    try {
      const updated = await bookingApi.cancel(booking.pnr, lastName)
      onCancelled(updated)
    } catch (err) {
      setError(parseApiError(err).message)
    } finally {
      setSubmitting(false)
    }
  }

  const held = booking.status === 'HELD'

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={held ? 'Cancel this reservation?' : 'Cancel booking and request refund'}
      footer={
        <>
          <Button variant="secondary" onClick={onClose}>
            Keep booking
          </Button>
          <Button variant="danger" onClick={confirm} loading={submitting} disabled={!quote}>
            Cancel booking
          </Button>
        </>
      }
    >
      {error && <Alert tone="danger">{error}</Alert>}
      {!quote && !error && <Spinner />}
      {quote && (
        <>
          {!held && (
            <PriceLines
              currency={quote.currency}
              lines={[
                { label: 'Amount paid', amount: quote.amountPaid, always: true },
                { label: 'Cancellation fees', amount: -quote.cancellationFees },
                { label: 'Non-refundable charges', amount: -quote.nonRefundableCharges },
              ]}
              total={quote.refundAmount}
              totalLabel="Refund amount"
            />
          )}
          <ul className={styles.notes}>
            {quote.notes.map((note) => (
              <li key={note}>{note}</li>
            ))}
          </ul>
          <p className={styles.warning}>
            This applies to all passengers and flights in booking {booking.pnr} and cannot be undone.
          </p>
        </>
      )}
    </Modal>
  )
}
