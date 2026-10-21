import type { BoardingPass, CheckInOverview, CheckInRequest } from '../types/checkin'
import client from './client'

export const checkInApi = {
  /** Finds a booking for check-in using its reference and a passenger's last name. */
  async retrieve(pnr: string, lastName: string): Promise<CheckInOverview> {
    const response = await client.post<CheckInOverview>('/check-in/retrieve', { pnr, lastName })
    return response.data
  },

  async checkIn(pnr: string, segmentId: number, request: CheckInRequest): Promise<BoardingPass[]> {
    const response = await client.post<BoardingPass[]>(`/check-in/${pnr}/segments/${segmentId}`, request)
    return response.data
  },

  async boardingPasses(pnr: string, lastName: string): Promise<BoardingPass[]> {
    const response = await client.get<BoardingPass[]>(`/check-in/${pnr}/boarding-passes`, { params: { lastName } })
    return response.data
  },
}
