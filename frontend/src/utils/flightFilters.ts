import type { Option } from '../types/common'
import type { FlightOption } from '../types/flight'

export type SortOrder = 'departure' | 'price' | 'duration'

export type TimeWindow = 'early' | 'morning' | 'afternoon' | 'evening'

export const SORT_OPTIONS: Option<SortOrder>[] = [
  { value: 'departure', label: 'Departure time' },
  { value: 'price', label: 'Lowest price' },
  { value: 'duration', label: 'Shortest duration' },
]

/** Departure time filters. `includesHour` decides whether a departure hour (0-23) belongs to the window. */
export const TIME_WINDOWS: { value: TimeWindow; label: string; includesHour: (hour: number) => boolean }[] = [
  { value: 'early', label: 'Before 06:00', includesHour: (hour) => hour < 6 },
  { value: 'morning', label: '06:00 - 12:00', includesHour: (hour) => hour >= 6 && hour < 12 },
  { value: 'afternoon', label: '12:00 - 18:00', includesHour: (hour) => hour >= 12 && hour < 18 },
  { value: 'evening', label: 'After 18:00', includesHour: (hour) => hour >= 18 },
]

function departureHour(option: FlightOption): number {
  // departureLocal looks like "2026-10-22T06:00:00", so characters 11-13 are the hour.
  return Number(option.flight.departureLocal.slice(11, 13))
}

function compareFlights(a: FlightOption, b: FlightOption, sort: SortOrder): number {
  if (sort === 'price') {
    // Sold-out flights (no fare) go to the end.
    return (a.lowestAdultFare ?? Infinity) - (b.lowestAdultFare ?? Infinity)
  }
  if (sort === 'duration') {
    return a.flight.durationMinutes - b.flight.durationMinutes
  }
  return a.flight.departureUtc.localeCompare(b.flight.departureUtc)
}

/** Keeps flights departing in the selected time windows (all flights if none selected) and sorts them. */
export function applyFilters(options: FlightOption[], sort: SortOrder, windows: TimeWindow[]): FlightOption[] {
  const selectedWindows = TIME_WINDOWS.filter((window) => windows.includes(window.value))

  const filtered =
    selectedWindows.length === 0
      ? options
      : options.filter((option) => selectedWindows.some((window) => window.includesHour(departureHour(option))))

  return [...filtered].sort((a, b) => compareFlights(a, b, sort))
}
