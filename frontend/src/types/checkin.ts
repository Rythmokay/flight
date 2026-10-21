import type { BookingStatus, CouponStatus } from './booking'
import type { IsoInstant, LocalDateTime, PassengerType } from './common'
import type { CabinClass, FlightSummary } from './flight'

export interface CheckInPassenger {
  passengerId: number
  name: string
  type: PassengerType
  seatNumber: string | null
  status: CouponStatus
  checkedIn: boolean
  /** Name of the infant travelling with this passenger, if any. */
  infantName: string | null
}

/** One flight in the check-in screen. */
export interface CheckInSegment {
  segmentId: number
  flight: FlightSummary
  fareName: string
  opensAt: IsoInstant
  closesAt: IsoInstant
  open: boolean
  /** Explains why check-in is not open, when it isn't. */
  message: string | null
  passengers: CheckInPassenger[]
}

export interface CheckInOverview {
  pnr: string
  bookingStatus: BookingStatus
  segments: CheckInSegment[]
}

export interface CheckInRequest {
  lastName: string
  passengerIds: number[]
  acceptDangerousGoodsDeclaration: boolean
  confirmTravelDocuments: boolean
}

export interface BoardingPass {
  pnr: string
  /** Name as printed on the pass, e.g. "SHARMA/ANANYA MS". */
  passengerName: string
  ticketNumber: string
  frequentFlyerNumber: string | null
  flight: FlightSummary
  cabin: CabinClass
  fareName: string
  seatNumber: string
  boardingGroup: number
  sequenceNumber: number
  boardingTimeLocal: LocalDateTime
  gateClosesLocal: LocalDateTime
  priority: boolean
  loungeAccess: boolean
  infantName: string | null
  specialServices: string
  /** IATA bar-coded boarding pass (BCBP) data shown as the QR code. */
  barcodeData: string
}
