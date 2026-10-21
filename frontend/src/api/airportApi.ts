import type { Airport } from '../types/airport'
import client from './client'

export const airportApi = {
  /** Airports matching a city, airport name or code. */
  async search(query: string): Promise<Airport[]> {
    const response = await client.get<Airport[]>('/airports', { params: { q: query } })
    return response.data
  },

  async list(): Promise<Airport[]> {
    const response = await client.get<Airport[]>('/airports')
    return response.data
  },

  /** Airports with non-stop flights from the given airport. */
  async destinations(originCode: string): Promise<Airport[]> {
    const response = await client.get<Airport[]>(`/airports/${originCode}/destinations`)
    return response.data
  },
}
