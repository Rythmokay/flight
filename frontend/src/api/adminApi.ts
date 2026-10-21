import type { AdminBookingQuery, AdminFlightRow, DashboardStats, UpdateFlightRequest } from '../types/admin'
import type { BookingListItem } from '../types/booking'
import type { IsoDate, Page } from '../types/common'
import client from './client'

export const adminApi = {
  async dashboard(): Promise<DashboardStats> {
    const response = await client.get<DashboardStats>('/admin/dashboard')
    return response.data
  },

  async flights(date: IsoDate): Promise<AdminFlightRow[]> {
    const response = await client.get<AdminFlightRow[]>('/admin/flights', { params: { date } })
    return response.data
  },

  async updateFlight(flightId: number, request: UpdateFlightRequest): Promise<AdminFlightRow> {
    const response = await client.patch<AdminFlightRow>(`/admin/flights/${flightId}`, request)
    return response.data
  },

  async bookings(query: AdminBookingQuery): Promise<Page<BookingListItem>> {
    const response = await client.get<Page<BookingListItem>>('/admin/bookings', { params: query })
    return response.data
  },
}
