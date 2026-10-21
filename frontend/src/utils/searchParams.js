/** Serialises flight search criteria to and from the results page URL. */
export function searchToQuery(search) {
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

export function queryToSearch(params) {
  const origin = params.get('from')
  const destination = params.get('to')
  const departureDate = params.get('depart')
  if (!origin || !destination || !departureDate) return null
  const returnDate = params.get('return')
  return {
    tripType: returnDate ? 'ROUND_TRIP' : 'ONE_WAY',
    origin: origin.toUpperCase(),
    destination: destination.toUpperCase(),
    departureDate,
    returnDate: returnDate || null,
    adults: Number(params.get('adt') || 1),
    children: Number(params.get('chd') || 0),
    infants: Number(params.get('inf') || 0),
    cabin: params.get('cabin') || 'ECONOMY',
  }
}

export function toApiParams(search) {
  return {
    origin: search.origin,
    destination: search.destination,
    departureDate: search.departureDate,
    returnDate: search.tripType === 'ROUND_TRIP' ? search.returnDate : undefined,
    adults: search.adults,
    children: search.children,
    infants: search.infants,
    cabin: search.cabin,
  }
}
