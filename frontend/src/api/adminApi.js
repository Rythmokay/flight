import client from './client'

export const adminApi = {
  dashboard: () => client.get('/admin/dashboard').then((r) => r.data),
  flights: (date) => client.get('/admin/flights', { params: { date } }).then((r) => r.data),
  updateFlight: (id, payload) => client.patch(`/admin/flights/${id}`, payload).then((r) => r.data),
  bookings: (params) => client.get('/admin/bookings', { params }).then((r) => r.data),
}
