import { useCallback } from 'react'
import { bookingApi } from '../api/bookingApi'
import { manageSession } from '../utils/manageSession'
import { useAsync } from './useAsync'

/** Loads a booking by record locator, using remembered guest credentials when not signed in. */
export function useBooking(pnr) {
  const lastName = manageSession.lastNameFor(pnr)
  const loader = useCallback(() => bookingApi.get(pnr, lastName), [pnr, lastName])
  const state = useAsync(loader, [loader])
  return { ...state, booking: state.data, setBooking: state.setData, lastName }
}
