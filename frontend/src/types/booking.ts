import type { Gender, IsoDate, IsoInstant, Money, PassengerType, Title } from './common'
import type { CabinClass, FareFamily, FareRules, FlightSummary, TripType } from './flight'
import type { PaymentMethod, PaymentStatus } from './payment'
import type { SeatType } from './seat'

/**
 * HELD      seats reserved, waiting for payment
 * CONFIRMED paid and ticketed
 * CANCELLED cancelled by the customer (refund issued if any)
 * EXPIRED   not paid in time, seats released
 */
export type BookingStatus = 'HELD' | 'CONFIRMED' | 'CANCELLED' | 'EXPIRED'

/** Status of one passenger's ticket on one flight ("flight coupon"). */
export type CouponStatus = 'PENDING' | 'OPEN' | 'CHECKED_IN' | 'BOARDED' | 'REFUNDED' | 'VOID'

/** Special meal request codes (IATA SSR codes). */
export type MealPreference =
  | 'STANDARD'
  | 'VGML'
  | 'AVML'
  | 'VLML'
  | 'MOML'
  | 'KSML'
  | 'DBML'
  | 'GFML'
  | 'CHML'
  | 'BBML'

/** Special assistance request codes (IATA SSR codes). */
export type SpecialAssistance = 'NONE' | 'WCHR' | 'WCHS' | 'WCHC' | 'BLND' | 'DEAF' | 'MAAS'

export interface ContactDetails {
  email: string
  phoneCountryCode: string
  phoneNumber: string
}

/** One passenger on one flight: fare paid, seat and check-in state. */
export interface Coupon {
  segmentId: number
  couponNumber: number
  baseFare: Money
  taxes: Money
  seatNumber: string | null
  seatType: SeatType | null
  seatCharge: Money
  status: CouponStatus
  boardingSequence: number | null
}

export interface BookingPassenger {
  id: number
  type: PassengerType
  title: Title
  firstName: string
  lastName: string
  dateOfBirth: IsoDate
  gender: Gender
  nationality: string | null
  passportNumberMasked: string | null
  passportExpiry: IsoDate | null
  frequentFlyerNumber: string | null
  mealPreference: MealPreference
  specialAssistance: SpecialAssistance
  /** For infants: the adult whose lap they travel on. */
  accompanyingAdultId: number | null
  /** 13-digit e-ticket number, issued after payment. */
  ticketNumber: string | null
  coupons: Coupon[]
}

/** One flight within a booking. */
export interface BookingSegment {
  segmentId: number
  sequence: number
  direction: 'OUTBOUND' | 'INBOUND'
  flight: FlightSummary
  fareFamily: FareFamily
  fareName: string
  cabin: CabinClass
  bookingClass: string
  rules: FareRules
  checkInOpensAt: IsoInstant
  checkInClosesAt: IsoInstant
}

export interface PaymentSummary {
  method: PaymentMethod | null
  instrument: string
  transactionReference: string | null
  amount: Money
  status: PaymentStatus
  refundedAmount: Money | null
  paidAt: IsoInstant
}

/** What the customer is allowed to do with the booking right now. */
export interface BookingActions {
  canPay: boolean
  canSelectSeats: boolean
  canCancel: boolean
  canCheckIn: boolean
}

/** A full booking, also called a PNR (passenger name record). */
export interface Booking {
  pnr: string
  status: BookingStatus
  tripType: TripType
  currency: string
  createdAt: IsoInstant
  holdExpiresAt: IsoInstant | null
  confirmedAt: IsoInstant | null
  cancelledAt: IsoInstant | null
  contact: ContactDetails
  segments: BookingSegment[]
  passengers: BookingPassenger[]
  baseFareTotal: Money
  taxTotal: Money
  seatChargeTotal: Money
  totalAmount: Money
  refundAmount: Money | null
  milesEarned: number
  payment: PaymentSummary | null
  actions: BookingActions
}

/** A booking as shown in a list ("My trips", admin search). */
export interface BookingListItem {
  pnr: string
  status: BookingStatus
  tripType: TripType
  createdAt: IsoInstant
  passengerCount: number
  leadPassenger: string
  totalAmount: Money
  currency: string
  flights: FlightSummary[]
}

export interface CancellationQuote {
  pnr: string
  amountPaid: Money
  cancellationFees: Money
  nonRefundableCharges: Money
  refundAmount: Money
  currency: string
  notes: string[]
}

/** A passenger as sent when creating a booking. */
export interface PassengerPayload {
  type: PassengerType
  title: Title
  firstName: string
  lastName: string
  dateOfBirth: IsoDate
  gender: Gender
  nationality?: string
  passportNumber?: string
  passportExpiry?: IsoDate
  passportIssuingCountry?: string
  frequentFlyerNumber?: string
  mealPreference: MealPreference
  specialAssistance: SpecialAssistance
  /** For infants: position of their adult in the passenger list. */
  accompanyingAdultIndex?: number
}

export interface CreateBookingRequest {
  tripType: TripType
  fareIds: number[]
  passengers: PassengerPayload[]
  contact: ContactDetails
}

export interface SeatAssignment {
  passengerId: number
  segmentId: number
  /** null removes the passenger's current seat. */
  seatNumber: string | null
}
