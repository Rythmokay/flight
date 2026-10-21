const LOCALE = 'en-IN'

const currencyFormatters = {}

export function formatMoney(amount, currency = 'INR') {
  if (amount === null || amount === undefined) return ''
  if (!currencyFormatters[currency]) {
    currencyFormatters[currency] = new Intl.NumberFormat(LOCALE, {
      style: 'currency',
      currency,
      maximumFractionDigits: 0,
    })
  }
  return currencyFormatters[currency].format(Number(amount))
}

/** Parses an ISO local date-time ("2026-10-22T06:00:00") without applying the browser's time zone. */
function parseLocal(value) {
  if (!value) return null
  const [date, time = '00:00'] = value.split('T')
  const [y, m, d] = date.split('-').map(Number)
  const [hh, mm] = time.split(':').map(Number)
  return new Date(y, m - 1, d, hh, mm)
}

export function formatTime(localDateTime) {
  const d = parseLocal(localDateTime)
  if (!d) return ''
  return d.toLocaleTimeString(LOCALE, { hour: '2-digit', minute: '2-digit', hour12: false })
}

export function formatDate(localDate, options = { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' }) {
  const d = parseLocal(localDate)
  if (!d) return ''
  return d.toLocaleDateString('en-GB', options)
}

export function formatShortDate(localDate) {
  return formatDate(localDate, { weekday: 'short', day: 'numeric', month: 'short' })
}

export function formatDateTime(isoInstant) {
  if (!isoInstant) return ''
  return new Date(isoInstant).toLocaleString('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

export function formatDuration(minutes) {
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  return `${h}h ${String(m).padStart(2, '0')}m`
}

export function toIsoDate(date) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

export function addDays(isoDate, days) {
  const d = parseLocal(isoDate)
  d.setDate(d.getDate() + days)
  return toIsoDate(d)
}

export function todayIso() {
  return toIsoDate(new Date())
}

export function titleCase(value) {
  if (!value) return ''
  return value.charAt(0) + value.slice(1).toLowerCase()
}

export function formatEnum(value) {
  if (!value) return ''
  return value
    .split('_')
    .map((part) => titleCase(part))
    .join(' ')
}

export function passengerName(p) {
  return `${titleCase(p.title)} ${p.firstName} ${p.lastName}`
}

export function formatTicketNumber(ticketNumber) {
  if (!ticketNumber) return ''
  return `${ticketNumber.slice(0, 3)}-${ticketNumber.slice(3)}`
}

export function pluralize(count, singular, plural = `${singular}s`) {
  return `${count} ${count === 1 ? singular : plural}`
}
