import type { Booking } from './booking'

export type PaymentMethod = 'CARD' | 'UPI' | 'NET_BANKING' | 'WALLET' | 'OTHER'

export type PaymentStatus = 'PENDING' | 'SUCCEEDED' | 'FAILED' | 'REFUNDED' | 'PARTIALLY_REFUNDED'

export type PaymentProvider = 'SANDBOX' | 'RAZORPAY'

/** Tells the payment page whether to use Razorpay or the built-in sandbox form. */
export interface PaymentConfig {
  provider: PaymentProvider
  razorpayKeyId: string | null
  testMode: boolean
}

export interface CardDetails {
  holderName: string
  number: string
  expiryMonth: number
  expiryYear: number
  cvv: string
}

/** Payment sent to the sandbox gateway. */
export interface PaymentRequest {
  method: 'CARD' | 'UPI' | 'NET_BANKING'
  card?: CardDetails
  upiId?: string
  bankCode?: string
  acceptFareRules: boolean
}

export interface PaymentResponse {
  approved: boolean
  message: string
  booking: Booking
}

/** Details our server returns so the browser can open Razorpay Checkout. */
export interface RazorpayOrder {
  keyId: string
  orderId: string
  /** Amount in paise (₹1 = 100 paise). */
  amount: number
  currency: string
  merchantName: string
  description: string
  customerName: string
  customerEmail: string
  customerContact: string
}

/** What Razorpay Checkout gives us after a successful payment. */
export interface RazorpayVerification {
  razorpayOrderId: string
  razorpayPaymentId: string
  razorpaySignature: string
}
