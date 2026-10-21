import Badge from './Badge'
import { BOOKING_STATUS, FLIGHT_STATUS } from '../../utils/constants'

export function BookingStatusBadge({ status }) {
  const meta = BOOKING_STATUS[status] || { label: status, tone: 'neutral' }
  return <Badge tone={meta.tone}>{meta.label}</Badge>
}

export function FlightStatusBadge({ status }) {
  const meta = FLIGHT_STATUS[status] || { label: status, tone: 'neutral' }
  return <Badge tone={meta.tone}>{meta.label}</Badge>
}
