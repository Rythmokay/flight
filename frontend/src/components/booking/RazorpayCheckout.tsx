import { useState } from 'react'
import { isAxiosError } from 'axios'
import { CreditCard, Landmark, Lock, Smartphone, Wallet } from 'lucide-react'
import { bookingApi } from '../../api/bookingApi'
import { parseApiError } from '../../utils/errors'
import { formatMoney } from '../../utils/format'
import { loadRazorpay, type RazorpaySuccessResponse } from '../../utils/loadRazorpay'
import type { Booking } from '../../types/booking'
import Button from '../ui/Button'
import Checkbox from '../ui/Checkbox'
import styles from './RazorpayCheckout.module.css'

const METHODS = [
  { icon: CreditCard, label: 'Cards' },
  { icon: Smartphone, label: 'UPI' },
  { icon: Landmark, label: 'Net banking' },
  { icon: Wallet, label: 'Wallets' },
]

/**
 * Pays for a held booking with Razorpay Standard Checkout: creates an order on our server, opens
 * Razorpay's window, then sends the signed result back to our server for verification and ticketing.
 */
interface RazorpayCheckoutProps {
  booking: Booking
  lastName?: string
  /** Called after our server has verified the payment and issued tickets. */
  onSuccess: () => void
  /** Called with a message to show, or null to clear a previous message. */
  onError: (message: string | null) => void
}

export default function RazorpayCheckout({ booking, lastName, onSuccess, onError }: RazorpayCheckoutProps) {
  const [acceptFareRules, setAcceptFareRules] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const pay = async () => {
    if (!acceptFareRules) {
      setError('Please accept to continue')
      return
    }
    setError(null)
    setBusy(true)
    onError(null)
    try {
      const [Razorpay, order] = await Promise.all([loadRazorpay(), bookingApi.createRazorpayOrder(booking.pnr, lastName)])
      const checkout = new Razorpay({
        key: order.keyId,
        order_id: order.orderId,
        amount: order.amount,
        currency: order.currency,
        name: order.merchantName,
        description: order.description,
        prefill: { name: order.customerName, email: order.customerEmail, contact: order.customerContact },
        notes: { pnr: booking.pnr },
        theme: { color: '#2563eb' },
        handler: async (response: RazorpaySuccessResponse) => {
          try {
            const result = await bookingApi.verifyRazorpayPayment(
              booking.pnr,
              {
                razorpayOrderId: response.razorpay_order_id,
                razorpayPaymentId: response.razorpay_payment_id,
                razorpaySignature: response.razorpay_signature,
              },
              lastName,
            )
            if (result.approved) onSuccess()
            else onError(result.message)
          } catch (err) {
            onError(parseApiError(err).message)
          } finally {
            setBusy(false)
          }
        },
        modal: {
          ondismiss: () => setBusy(false),
        },
      })
      checkout.on('payment.failed', (event) => {
        onError(event.error?.description || 'Your payment could not be completed. Please try again.')
      })
      checkout.open()
    } catch (err) {
      // API errors carry a server message; script-loading errors are plain Errors.
      onError(isAxiosError(err) ? parseApiError(err).message : (err as Error).message)
      setBusy(false)
    }
  }

  return (
    <div className={styles.wrapper}>
      <div className={styles.provider}>
        <p className={styles.providerText}>
          You'll pay securely through <strong>Razorpay</strong>. Your card and bank details are entered in Razorpay's window,
          not on this site.
        </p>
        <ul className={styles.methods}>
          {METHODS.map(({ icon: Icon, label }) => (
            <li key={label}>
              <Icon size={16} aria-hidden /> {label}
            </li>
          ))}
        </ul>
      </div>

      <Checkbox
        checked={acceptFareRules}
        onChange={(event) => {
          setAcceptFareRules(event.target.checked)
          setError(null)
        }}
        error={error ?? undefined}
        label="I have read and accept the fare rules, the Conditions of Carriage and the dangerous goods policy. I confirm the passenger names match their travel documents."
      />

      <Button size="lg" fullWidth icon={Lock} loading={busy} onClick={pay}>
        Pay {formatMoney(booking.totalAmount, booking.currency)}
      </Button>
    </div>
  )
}
