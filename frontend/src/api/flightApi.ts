import type { IsoDate } from '../types/common'
import type { CabinClass, FlightSearchResponse, FlightStatusResult, LowFareDay } from '../types/flight'
import client from './client'

/** Query parameters accepted by GET /flights/search. */
export interface FlightSearchParams {
  origin: string
  destination: string
  departureDate: IsoDate
  returnDate?: IsoDate
  adults: number
  children: number
  infants: number
  cabin: CabinClass
}

export interface LowFareParams {
  origin: string
  destination: string
  date: IsoDate
  cabin: CabinClass
}

/** Search either by flight number or by route (origin + destination). */
export interface FlightStatusParams {
  date: IsoDate
  flightNumber?: string
  origin?: string
  destination?: string
}

export const flightApi = {
  async search(params: FlightSearchParams): Promise<FlightSearchResponse> {
    const response = await client.get<FlightSearchResponse>('/flights/search', { params })
    return response.data
  },

  async lowFares(params: LowFareParams): Promise<LowFareDay[]> {
    const response = await client.get<LowFareDay[]>('/flights/low-fares', { params })
    return response.data
  },

  async status(params: FlightStatusParams): Promise<FlightStatusResult[]> {
    const response = await client.get<FlightStatusResult[]>('/flights/status', { params })
    return response.data
  },
}
