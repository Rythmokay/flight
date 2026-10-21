export interface Airport {
  /** Three-letter IATA code, e.g. "DEL". */
  iataCode: string
  /** Four-letter ICAO code, e.g. "VIDP". */
  icaoCode: string
  name: string
  city: string
  country: string
  countryCode: string
  timezone: string
}
