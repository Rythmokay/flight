import type { BookingStatus } from './booking'
import type { Money } from './common'
import type { FlightStatus, FlightSummary } from './flight'

export interface DashboardStats {
  totalBookings: number
  confirmedBookings: number
  heldBookings: number
  cancelledBookings: number
  bookingsLast24Hours: number
  confirmedRevenue: Money
  currency: string
  flightsToday: number
  registeredMembers: number
}

export interface AdminFlightRow {
  flight: FlightSummary
  operationalStatus: FlightStatus
  delayMinutes: number
  capacity: number
  seatsSold: number
  loadFactorPercent: number
}

/** Operations staff can only set these; the others follow from the schedule. */
export type SettableFlightStatus = 'SCHEDULED' | 'DELAYED' | 'CANCELLED'

export interface UpdateFlightRequest {
  status: SettableFlightStatus
  delayMinutes: number
  gate?: string
}

export interface AdminBookingQuery {
  status?: BookingStatus
  q?: string
  page: number
  size: number
}
