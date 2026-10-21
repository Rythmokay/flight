import type { FlightSearchParams } from '../api/flightApi'
import type { CabinClass, FlightSearch } from '../types/flight'

/**
 * The results page keeps the search in its URL (e.g. /flights?from=DEL&to=BOM&depart=...),
 * so results can be bookmarked, shared and reloaded.
 */
export function searchToQuery(search: FlightSearch): string {
  const params = new URLSearchParams({
    trip: search.tripType,
    from: search.origin,
    to: search.destination,
    depart: search.departureDate,
    adt: String(search.adults),
    chd: String(search.children),
    inf: String(search.infants),
    cabin: search.cabin,
  })
  if (search.tripType === 'ROUND_TRIP' && search.returnDate) {
    params.set('return', search.returnDate)
  }
  return params.toString()
}

/** Reads the search back out of the URL. Returns null when required values are missing. */
export function queryToSearch(params: URLSearchParams): FlightSearch | null {
  const origin = params.get('from')
  const destination = params.get('to')
  const departureDate = params.get('depart')
  if (!origin || !destination || !departureDate) {
    return null
  }

  const returnDate = params.get('return')
  const cabin: CabinClass = params.get('cabin') === 'BUSINESS' ? 'BUSINESS' : 'ECONOMY'

  return {
    tripType: returnDate ? 'ROUND_TRIP' : 'ONE_WAY',
    origin: origin.toUpperCase(),
    destination: destination.toUpperCase(),
    departureDate,
    returnDate,
    adults: Number(params.get('adt') || 1),
    children: Number(params.get('chd') || 0),
    infants: Number(params.get('inf') || 0),
    cabin,
  }
}

/** Converts the search into the query parameters the flight search API expects. */
export function toApiParams(search: FlightSearch): FlightSearchParams {
  return {
    origin: search.origin,
    destination: search.destination,
    departureDate: search.departureDate,
    returnDate: search.tripType === 'ROUND_TRIP' && search.returnDate ? search.returnDate : undefined,
    adults: search.adults,
    children: search.children,
    infants: search.infants,
    cabin: search.cabin,
  }
}
