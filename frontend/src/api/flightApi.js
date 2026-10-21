import client from './client'

export const flightApi = {
  search: (params) => client.get('/flights/search', { params }).then((r) => r.data),
  lowFares: (params) => client.get('/flights/low-fares', { params }).then((r) => r.data),
  status: (params) => client.get('/flights/status', { params }).then((r) => r.data),
}
