/**
 * Small types shared across the app.
 *
 * Dates and times arrive from the API as strings:
 *  - `IsoDate`          "2026-10-22"            a calendar date
 *  - `LocalDateTime`    "2026-10-22T06:00:00"   a wall-clock time at an airport (no time zone)
 *  - `IsoInstant`       "2026-10-22T00:30:00Z"  an exact moment in UTC
 */
export type IsoDate = string
export type LocalDateTime = string
export type IsoInstant = string

/** Money amounts are sent as JSON numbers, e.g. 7672 for ₹7,672. */
export type Money = number

/** Name prefixes accepted on airline tickets. MSTR and MISS are for children and infants. */
export type Title = 'MR' | 'MRS' | 'MS' | 'DR' | 'MSTR' | 'MISS'

export type Gender = 'MALE' | 'FEMALE' | 'UNSPECIFIED'

/** IATA passenger types: adult (12+), child (2-11) and infant (under 2, on an adult's lap). */
export type PassengerType = 'ADT' | 'CHD' | 'INF'

/** A choice in a <select> or radio group. */
export interface Option<T extends string = string> {
  value: T
  label: string
}

/** Error body returned by the API for any failed request. */
export interface ApiErrorBody {
  status: number
  code?: string
  message?: string
  fieldErrors?: Record<string, string>
}

/** One page of results from a paginated endpoint. */
export interface Page<T> {
  content: T[]
  page: {
    number: number
    size: number
    totalElements: number
    totalPages: number
  }
}
