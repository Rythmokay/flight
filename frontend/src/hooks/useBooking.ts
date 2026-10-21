import { bookingApi } from '../api/bookingApi'
import type { Booking } from '../types/booking'
import { manageSession } from '../utils/manageSession'
import { useAsync } from './useAsync'

/**
 * Loads a booking by its reference. Signed-in members are recognised by their token;
 * guests are recognised by the last name they entered on the "Manage booking" page.
 */
export function useBooking(pnr: string) {
  const lastName = manageSession.lastNameFor(pnr)
  const state = useAsync<Booking>(() => bookingApi.get(pnr, lastName), [pnr, lastName])

  return {
    booking: state.data,
    setBooking: state.setData,
    error: state.error,
    loading: state.loading,
    reload: state.reload,
    lastName,
  }
}
