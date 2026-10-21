import type { Airport } from './airport'
import type { IsoDate, IsoInstant, LocalDateTime, Money, PassengerType } from './common'

export type CabinClass = 'ECONOMY' | 'BUSINESS'

/** Branded fares. Each one has its own baggage, change and refund rules. */
export type FareFamily = 'ECONOMY_SAVER' | 'ECONOMY_CLASSIC' | 'ECONOMY_FLEX' | 'BUSINESS_CLASSIC' | 'BUSINESS_FLEX'

export type FlightStatus = 'SCHEDULED' | 'DELAYED' | 'BOARDING' | 'GATE_CLOSED' | 'DEPARTED' | 'LANDED' | 'CANCELLED'

/** Everything about one dated flight, e.g. AX 101 from Delhi to Mumbai on 22 Oct. */
export interface FlightSummary {
  flightId: number
  flightNumber: string
  operatingCarrier: string
  origin: Airport
  destination: Airport
  departureLocal: LocalDateTime
  arrivalLocal: LocalDateTime
  departureUtc: IsoInstant
  arrivalUtc: IsoInstant
  estimatedDepartureLocal: LocalDateTime | null
  durationMinutes: number
  /** 1 when the flight lands the day after it departs. */
  arrivalDayOffset: number
  departureTerminal: string | null
  arrivalTerminal: string | null
  departureGate: string | null
  aircraft: string
  aircraftCode: string
  distanceMiles: number
  international: boolean
  status: FlightStatus
}

/** What a fare includes. Fees are in rupees. */
export interface FareRules {
  cabinBaggageKg: number
  checkedBaggageKg: number
  changeFee: number
  refundable: boolean
  cancellationFee: number
  standardSeatIncluded: boolean
  preferredSeatIncluded: boolean
  priorityServices: boolean
  loungeAccess: boolean
  milesEarnPercent: number
}

export interface TaxLine {
  description: string
  amount: Money
}

/** Price of one passenger of a given type. */
export interface PriceBreakdown {
  passengerType: PassengerType
  baseFare: Money
  taxes: Money
  total: Money
  taxLines: TaxLine[]
}

/** One fare (e.g. "Saver") offered on a flight. */
export interface FareOption {
  fareId: number
  fareFamily: FareFamily
  displayName: string
  cabin: CabinClass
  /** Reservation booking designator, e.g. "V". */
  bookingClass: string
  adultFare: Money
  totalForAllPassengers: Money
  seatsRemaining: number
  available: boolean
  milesEarned: number
  breakdown: PriceBreakdown[]
  rules: FareRules
}

/** A flight in the search results together with its fares. */
export interface FlightOption {
  flight: FlightSummary
  /** Cheapest available adult fare, or null when the flight is sold out. */
  lowestAdultFare: Money | null
  fares: FareOption[]
}

export interface PassengerCounts {
  adults: number
  children: number
  infants: number
}

export interface FlightSearchResponse {
  origin: Airport
  destination: Airport
  departureDate: IsoDate
  returnDate: IsoDate | null
  passengers: PassengerCounts
  cabin: CabinClass
  currency: string
  outbound: FlightOption[]
  inbound: FlightOption[]
}

/** Cheapest fare on one day, used by the date ribbon. */
export interface LowFareDay {
  date: IsoDate
  lowestAdultFare: Money | null
}

export interface FlightStatusResult {
  flight: FlightSummary
  status: FlightStatus
  estimatedDepartureLocal: LocalDateTime
  delayMinutes: number
  remarks: string
}

export type TripType = 'ONE_WAY' | 'ROUND_TRIP'

/** The search a customer typed in (kept in the URL of the results page). */
export interface FlightSearch extends PassengerCounts {
  tripType: TripType
  origin: string
  destination: string
  departureDate: IsoDate
  returnDate: IsoDate | null
  cabin: CabinClass
}

/** A flight and the fare the customer picked for it. */
export interface FareSelection {
  flight: FlightSummary
  fare: FareOption
}
