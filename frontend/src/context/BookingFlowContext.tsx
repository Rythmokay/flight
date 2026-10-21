import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import type { FareSelection, FlightSearch } from '../types/flight'

const STORAGE_KEY = 'rythm.bookingFlow'

/** What the customer has chosen so far, before the booking is created. */
interface BookingFlowState {
  search: FlightSearch | null
  outbound: FareSelection | null
  inbound: FareSelection | null
}

export type Direction = 'outbound' | 'inbound'

interface BookingFlowContextValue extends BookingFlowState {
  /** Starts a new search. Previous fare choices are cleared if the search changed. */
  startSearch: (search: FlightSearch) => void
  selectFare: (direction: Direction, selection: FareSelection | null) => void
  reset: () => void
}

const EMPTY_FLOW: BookingFlowState = { search: null, outbound: null, inbound: null }

/** Restores the flow from sessionStorage so a page refresh doesn't lose the customer's choices. */
function loadSavedFlow(): BookingFlowState {
  try {
    const saved = sessionStorage.getItem(STORAGE_KEY)
    return saved ? { ...EMPTY_FLOW, ...(JSON.parse(saved) as BookingFlowState) } : EMPTY_FLOW
  } catch {
    return EMPTY_FLOW
  }
}

const BookingFlowContext = createContext<BookingFlowContextValue | null>(null)

export function BookingFlowProvider({ children }: { children: ReactNode }) {
  const [flow, setFlow] = useState<BookingFlowState>(loadSavedFlow)

  useEffect(() => {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(flow))
  }, [flow])

  const startSearch = useCallback((search: FlightSearch) => {
    setFlow((current) => {
      const sameSearch = JSON.stringify(current.search) === JSON.stringify(search)
      return sameSearch ? current : { search, outbound: null, inbound: null }
    })
  }, [])

  const selectFare = useCallback((direction: Direction, selection: FareSelection | null) => {
    setFlow((current) => ({ ...current, [direction]: selection }))
  }, [])

  const reset = useCallback(() => setFlow(EMPTY_FLOW), [])

  const value = useMemo(() => ({ ...flow, startSearch, selectFare, reset }), [flow, startSearch, selectFare, reset])

  return <BookingFlowContext.Provider value={value}>{children}</BookingFlowContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useBookingFlow(): BookingFlowContextValue {
  const context = useContext(BookingFlowContext)
  if (!context) {
    throw new Error('useBookingFlow must be used inside <BookingFlowProvider>')
  }
  return context
}
