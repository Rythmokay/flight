const CHECKOUT_URL = 'https://checkout.razorpay.com/v1/checkout.js'

/** The small part of Razorpay Checkout's options that we use. */
export interface RazorpayOptions {
  key: string
  order_id: string
  amount: number
  currency: string
  name: string
  description: string
  prefill: { name: string; email: string; contact: string }
  notes?: Record<string, string>
  theme?: { color: string }
  handler: (response: RazorpaySuccessResponse) => void
  modal?: { ondismiss?: () => void }
}

/** What Razorpay passes to `handler` when a payment succeeds. */
export interface RazorpaySuccessResponse {
  razorpay_payment_id: string
  razorpay_order_id: string
  razorpay_signature: string
}

export interface RazorpayFailureResponse {
  error?: { description?: string }
}

export interface RazorpayCheckout {
  open: () => void
  on: (event: 'payment.failed', callback: (response: RazorpayFailureResponse) => void) => void
}

export type RazorpayConstructor = new (options: RazorpayOptions) => RazorpayCheckout

// Razorpay's script adds `window.Razorpay`; tell TypeScript about it.
declare global {
  interface Window {
    Razorpay?: RazorpayConstructor
  }
}

let loadingScript: Promise<RazorpayConstructor> | undefined

/** Loads Razorpay Checkout the first time it is needed and returns the Razorpay constructor. */
export function loadRazorpay(): Promise<RazorpayConstructor> {
  if (window.Razorpay) {
    return Promise.resolve(window.Razorpay)
  }
  if (!loadingScript) {
    loadingScript = new Promise((resolve, reject) => {
      const script = document.createElement('script')
      script.src = CHECKOUT_URL
      script.async = true
      script.onload = () => {
        if (window.Razorpay) resolve(window.Razorpay)
        else reject(new Error('Razorpay Checkout did not load correctly.'))
      }
      script.onerror = () => {
        loadingScript = undefined
        reject(new Error('Could not load Razorpay Checkout. Check your internet connection and try again.'))
      }
      document.body.appendChild(script)
    })
  }
  return loadingScript
}
