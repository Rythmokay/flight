/**
 * Remembers the booking reference and last name a guest used to open a booking,
 * so later requests (seats, payment, check-in) work without putting their name in the URL.
 * Stored per browser tab in sessionStorage.
 */
const STORAGE_KEY = 'rythm.manageCredentials'

/** Booking reference -> last name. */
type SavedCredentials = Record<string, string>

function readAll(): SavedCredentials {
  try {
    return JSON.parse(sessionStorage.getItem(STORAGE_KEY) || '{}') as SavedCredentials
  } catch {
    return {}
  }
}

export const manageSession = {
  remember(pnr: string, lastName: string): void {
    const saved = readAll()
    saved[pnr.toUpperCase()] = lastName
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(saved))
  },

  lastNameFor(pnr: string | undefined): string | undefined {
    if (!pnr) return undefined
    return readAll()[pnr.toUpperCase()]
  },
}
