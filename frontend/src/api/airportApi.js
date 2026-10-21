import client from './client'

export const airportApi = {
  search: (q) => client.get('/airports', { params: { q } }).then((r) => r.data),
  list: () => client.get('/airports').then((r) => r.data),
  destinations: (origin) => client.get(`/airports/${origin}/destinations`).then((r) => r.data),
}
