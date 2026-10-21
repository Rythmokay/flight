const CHECKOUT_URL = 'https://checkout.razorpay.com/v1/checkout.js'

let loading

/** Loads Razorpay Checkout once, on demand, and resolves with the Razorpay constructor. */
export function loadRazorpay() {
  if (window.Razorpay) return Promise.resolve(window.Razorpay)
  if (!loading) {
    loading = new Promise((resolve, reject) => {
      const script = document.createElement('script')
      script.src = CHECKOUT_URL
      script.async = true
      script.onload = () => resolve(window.Razorpay)
      script.onerror = () => {
        loading = undefined
        reject(new Error('Could not load Razorpay Checkout. Check your internet connection and try again.'))
      }
      document.body.appendChild(script)
    })
  }
  return loading
}
