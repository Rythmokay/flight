import client from './client'

/** lastName is only needed when the booking is accessed without signing in. */
const withLastName = (lastName) => (lastName ? { params: { lastName } } : undefined)

export const bookingApi = {
  create: (payload) => client.post('/bookings', payload).then((r) => r.data),
  mine: () => client.get('/bookings').then((r) => r.data),
  get: (pnr, lastName) => client.get(`/bookings/${pnr}`, withLastName(lastName)).then((r) => r.data),
  seatMap: (pnr, segmentId, lastName) =>
    client.get(`/bookings/${pnr}/segments/${segmentId}/seat-map`, withLastName(lastName)).then((r) => r.data),
  assignSeats: (pnr, assignments, lastName) =>
    client.put(`/bookings/${pnr}/seats`, { assignments }, withLastName(lastName)).then((r) => r.data),
  pay: (pnr, payment, lastName) =>
    client.post(`/bookings/${pnr}/payment`, payment, withLastName(lastName)).then((r) => r.data),
  createRazorpayOrder: (pnr, lastName) =>
    client.post(`/bookings/${pnr}/payment/razorpay-order`, { acceptFareRules: true }, withLastName(lastName)).then((r) => r.data),
  verifyRazorpayPayment: (pnr, payload, lastName) =>
    client.post(`/bookings/${pnr}/payment/razorpay-verify`, payload, withLastName(lastName)).then((r) => r.data),
  cancellationQuote: (pnr, lastName) =>
    client.get(`/bookings/${pnr}/cancellation-quote`, withLastName(lastName)).then((r) => r.data),
  cancel: (pnr, lastName) => client.post(`/bookings/${pnr}/cancel`, null, withLastName(lastName)).then((r) => r.data),
}
