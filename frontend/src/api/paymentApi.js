import client from './client'

export const paymentApi = {
  config: () => client.get('/payments/config').then((r) => r.data),
}
