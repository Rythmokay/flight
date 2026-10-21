import type {
  Booking,
  BookingListItem,
  CancellationQuote,
  CreateBookingRequest,
  SeatAssignment,
} from '../types/booking'
import type { PaymentRequest, PaymentResponse, RazorpayOrder, RazorpayVerification } from '../types/payment'
import type { SeatMap } from '../types/seat'
import client from './client'

/**
 * Guests (not signed in) prove they own a booking by sending a passenger's last name.
 * Signed-in members don't need it, so it is only added when we have one.
 */
function lastNameParam(lastName?: string) {
  return lastName ? { params: { lastName } } : undefined
}

export const bookingApi = {
  async create(request: CreateBookingRequest): Promise<Booking> {
    const response = await client.post<Booking>('/bookings', request)
    return response.data
  },

  /** Bookings made by the signed-in member. */
  async mine(): Promise<BookingListItem[]> {
    const response = await client.get<BookingListItem[]>('/bookings')
    return response.data
  },

  async get(pnr: string, lastName?: string): Promise<Booking> {
    const response = await client.get<Booking>(`/bookings/${pnr}`, lastNameParam(lastName))
    return response.data
  },

  async seatMap(pnr: string, segmentId: number, lastName?: string): Promise<SeatMap> {
    const url = `/bookings/${pnr}/segments/${segmentId}/seat-map`
    const response = await client.get<SeatMap>(url, lastNameParam(lastName))
    return response.data
  },

  async assignSeats(pnr: string, assignments: SeatAssignment[], lastName?: string): Promise<Booking> {
    const response = await client.put<Booking>(`/bookings/${pnr}/seats`, { assignments }, lastNameParam(lastName))
    return response.data
  },

  /** Pays with the built-in sandbox gateway (used when Razorpay is not configured). */
  async pay(pnr: string, payment: PaymentRequest, lastName?: string): Promise<PaymentResponse> {
    const response = await client.post<PaymentResponse>(`/bookings/${pnr}/payment`, payment, lastNameParam(lastName))
    return response.data
  },

  /** Step 1 of a Razorpay payment: our server creates a Razorpay order for the booking. */
  async createRazorpayOrder(pnr: string, lastName?: string): Promise<RazorpayOrder> {
    const url = `/bookings/${pnr}/payment/razorpay-order`
    const response = await client.post<RazorpayOrder>(url, { acceptFareRules: true }, lastNameParam(lastName))
    return response.data
  },

  /** Step 3 of a Razorpay payment: our server verifies the payment and issues tickets. */
  async verifyRazorpayPayment(pnr: string, verification: RazorpayVerification, lastName?: string): Promise<PaymentResponse> {
    const url = `/bookings/${pnr}/payment/razorpay-verify`
    const response = await client.post<PaymentResponse>(url, verification, lastNameParam(lastName))
    return response.data
  },

  async cancellationQuote(pnr: string, lastName?: string): Promise<CancellationQuote> {
    const url = `/bookings/${pnr}/cancellation-quote`
    const response = await client.get<CancellationQuote>(url, lastNameParam(lastName))
    return response.data
  },

  async cancel(pnr: string, lastName?: string): Promise<Booking> {
    const response = await client.post<Booking>(`/bookings/${pnr}/cancel`, null, lastNameParam(lastName))
    return response.data
  },
}
