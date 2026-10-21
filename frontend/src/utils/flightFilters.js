export const SORT_OPTIONS = [
  { value: 'departure', label: 'Departure time' },
  { value: 'price', label: 'Lowest price' },
  { value: 'duration', label: 'Shortest duration' },
]

export const TIME_WINDOWS = [
  { value: 'early', label: 'Before 06:00', test: (h) => h < 6 },
  { value: 'morning', label: '06:00 - 12:00', test: (h) => h >= 6 && h < 12 },
  { value: 'afternoon', label: '12:00 - 18:00', test: (h) => h >= 12 && h < 18 },
  { value: 'evening', label: 'After 18:00', test: (h) => h >= 18 },
]

export function applyFilters(options, { sort, windows }) {
  const filtered = windows.length
    ? options.filter((o) => {
        const hour = Number(o.flight.departureLocal.slice(11, 13))
        return TIME_WINDOWS.filter((w) => windows.includes(w.value)).some((w) => w.test(hour))
      })
    : options

  const sorters = {
    departure: (a, b) => a.flight.departureUtc.localeCompare(b.flight.departureUtc),
    price: (a, b) => (a.lowestAdultFare ?? Infinity) - (b.lowestAdultFare ?? Infinity),
    duration: (a, b) => a.flight.durationMinutes - b.flight.durationMinutes,
  }
  return [...filtered].sort(sorters[sort])
}
