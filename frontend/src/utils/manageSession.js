/**
 * Remembers the booking reference + last name a guest used to retrieve a booking,
 * so subsequent manage-booking calls can be authorised without putting the name in the URL.
 */
const KEY = 'altair.manageCredentials'

function read() {
  try {
    return JSON.parse(sessionStorage.getItem(KEY)) || {}
  } catch {
    return {}
  }
}

export const manageSession = {
  remember(pnr, lastName) {
    sessionStorage.setItem(KEY, JSON.stringify({ ...read(), [pnr.toUpperCase()]: lastName }))
  },
  lastNameFor(pnr) {
    return pnr ? read()[pnr.toUpperCase()] : undefined
  },
}
