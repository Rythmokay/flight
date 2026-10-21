import type { IsoDate, IsoInstant, LocalDateTime, Title } from '../types/common'

const LOCALE = 'en-IN'

const currencyFormatters: Record<string, Intl.NumberFormat> = {}

/** 7672 -> "₹7,672" */
export function formatMoney(amount: number | null | undefined, currency = 'INR'): string {
  if (amount === null || amount === undefined) return ''
  if (!currencyFormatters[currency]) {
    currencyFormatters[currency] = new Intl.NumberFormat(LOCALE, {
      style: 'currency',
      currency,
      maximumFractionDigits: 0,
    })
  }
  return currencyFormatters[currency].format(amount)
}

/**
 * Turns "2026-10-22T06:00:00" (or "2026-10-22") into a Date using those exact numbers.
 * We avoid `new Date(string)` here because it would shift the time into the browser's time zone,
 * but airline times are always shown in the airport's own local time.
 */
function parseLocal(value: LocalDateTime | IsoDate): Date {
  const [datePart, timePart = '00:00'] = value.split('T')
  const [year, month, day] = datePart.split('-').map(Number)
  const [hours, minutes] = timePart.split(':').map(Number)
  return new Date(year, month - 1, day, hours, minutes)
}

/** "2026-10-22T06:00:00" -> "06:00" */
export function formatTime(localDateTime: LocalDateTime | null | undefined): string {
  if (!localDateTime) return ''
  return parseLocal(localDateTime).toLocaleTimeString(LOCALE, { hour: '2-digit', minute: '2-digit', hour12: false })
}

/** "2026-10-22" -> "Thu, 22 Oct 2026" (or any other format passed in `options`). */
export function formatDate(
  localDate: LocalDateTime | IsoDate | null | undefined,
  options: Intl.DateTimeFormatOptions = { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' },
): string {
  if (!localDate) return ''
  return parseLocal(localDate).toLocaleDateString('en-GB', options)
}

/** "2026-10-22" -> "Thu, 22 Oct" */
export function formatShortDate(localDate: LocalDateTime | IsoDate): string {
  return formatDate(localDate, { weekday: 'short', day: 'numeric', month: 'short' })
}

/** An exact moment ("2026-10-21T06:53:24Z") shown in the browser's time zone. */
export function formatDateTime(isoInstant: IsoInstant | null | undefined): string {
  if (!isoInstant) return ''
  return new Date(isoInstant).toLocaleString('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

/** 125 -> "2h 05m" */
export function formatDuration(minutes: number): string {
  const hours = Math.floor(minutes / 60)
  const rest = minutes % 60
  return `${hours}h ${String(rest).padStart(2, '0')}m`
}

/** A Date -> "2026-10-22" */
export function toIsoDate(date: Date): IsoDate {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/** addDays("2026-10-22", 3) -> "2026-10-25" */
export function addDays(isoDate: IsoDate, days: number): IsoDate {
  const date = parseLocal(isoDate)
  date.setDate(date.getDate() + days)
  return toIsoDate(date)
}

export function todayIso(): IsoDate {
  return toIsoDate(new Date())
}

/** "GOLD" -> "Gold" */
export function titleCase(value: string | null | undefined): string {
  if (!value) return ''
  return value.charAt(0) + value.slice(1).toLowerCase()
}

/** "GATE_CLOSED" -> "Gate Closed" */
export function formatEnum(value: string | null | undefined): string {
  if (!value) return ''
  return value
    .split('_')
    .map((part) => titleCase(part))
    .join(' ')
}

/** { title: 'MS', firstName: 'Ananya', lastName: 'Sharma' } -> "Ms Ananya Sharma" */
export function passengerName(person: { title: Title; firstName: string; lastName: string }): string {
  return `${titleCase(person.title)} ${person.firstName} ${person.lastName}`
}

/** "7841234567890" -> "784-1234567890" (airline code, then serial number) */
export function formatTicketNumber(ticketNumber: string | null | undefined): string {
  if (!ticketNumber) return ''
  return `${ticketNumber.slice(0, 3)}-${ticketNumber.slice(3)}`
}

/** pluralize(1, 'passenger') -> "1 passenger"; pluralize(3, 'passenger') -> "3 passengers" */
export function pluralize(count: number, singular: string, plural = `${singular}s`): string {
  return `${count} ${count === 1 ? singular : plural}`
}
