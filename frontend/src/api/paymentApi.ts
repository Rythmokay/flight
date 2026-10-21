import type { PaymentConfig } from '../types/payment'
import client from './client'

export const paymentApi = {
  /** Which payment provider the server is using (Razorpay or the sandbox). */
  async config(): Promise<PaymentConfig> {
    const response = await client.get<PaymentConfig>('/payments/config')
    return response.data
  },
}
