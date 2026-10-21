import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'

const STORAGE_KEY = 'altair.bookingFlow'

const emptyFlow = {
  search: null,
  outbound: null,
  inbound: null,
}

function load() {
  try {
    return { ...emptyFlow, ...JSON.parse(sessionStorage.getItem(STORAGE_KEY)) }
  } catch {
    return emptyFlow
  }
}

const BookingFlowContext = createContext(null)

/**
 * Holds the customer's selections between the search results and booking creation
 * (search criteria, chosen flights and fares). Persisted per browser tab.
 */
export function BookingFlowProvider({ children }) {
  const [flow, setFlow] = useState(load)

  useEffect(() => {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(flow))
  }, [flow])

  const startSearch = useCallback((search) => {
    setFlow((current) => {
      const same = JSON.stringify(current.search) === JSON.stringify(search)
      return same ? current : { search, outbound: null, inbound: null }
    })
  }, [])

  const selectFare = useCallback((direction, selection) => {
    setFlow((current) => ({ ...current, [direction]: selection }))
  }, [])

  const reset = useCallback(() => setFlow(emptyFlow), [])

  const value = useMemo(() => ({ ...flow, startSearch, selectFare, reset }), [flow, startSearch, selectFare, reset])

  return <BookingFlowContext.Provider value={value}>{children}</BookingFlowContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useBookingFlow() {
  const context = useContext(BookingFlowContext)
  if (!context) throw new Error('useBookingFlow must be used within BookingFlowProvider')
  return context
}
