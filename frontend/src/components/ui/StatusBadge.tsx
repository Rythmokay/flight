import type { BookingStatus } from '../../types/booking'
import type { FlightStatus } from '../../types/flight'
import { BOOKING_STATUS, FLIGHT_STATUS } from '../../utils/constants'
import Badge from './Badge'

export function BookingStatusBadge({ status }: { status: BookingStatus }) {
  const { label, tone } = BOOKING_STATUS[status]
  return <Badge tone={tone}>{label}</Badge>
}

export function FlightStatusBadge({ status }: { status: FlightStatus }) {
  const { label, tone } = FLIGHT_STATUS[status]
  return <Badge tone={tone}>{label}</Badge>
}
