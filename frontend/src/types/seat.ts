import type { Money } from './common'
import type { CabinClass, FareFamily } from './flight'

export type SeatType = 'STANDARD' | 'PREFERRED' | 'EXTRA_LEGROOM' | 'BUSINESS'

export type SeatPosition = 'WINDOW' | 'MIDDLE' | 'AISLE'

export interface Seat {
  seatNumber: string
  letter: string
  type: SeatType
  position: SeatPosition
  exitRow: boolean
  available: boolean
  /** What this passenger's fare pays for the seat (0 when included). */
  price: Money
  /** Passenger in this booking currently holding the seat, if any. */
  assignedPassengerId: number | null
}

export interface SeatRow {
  row: number
  exitRow: boolean
  seats: Seat[]
}

export interface SeatMap {
  segmentId: number
  flightNumber: string
  route: string
  aircraft: string
  cabin: CabinClass
  fareFamily: FareFamily
  /** Seat letters in display order; an empty string marks an aisle. */
  columns: string[]
  rows: SeatRow[]
}
