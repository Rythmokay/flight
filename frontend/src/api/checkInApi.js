import client from './client'

export const checkInApi = {
  retrieve: (pnr, lastName) => client.post('/check-in/retrieve', { pnr, lastName }).then((r) => r.data),
  checkIn: (pnr, segmentId, payload) =>
    client.post(`/check-in/${pnr}/segments/${segmentId}`, payload).then((r) => r.data),
  boardingPasses: (pnr, lastName) =>
    client.get(`/check-in/${pnr}/boarding-passes`, { params: { lastName } }).then((r) => r.data),
}
