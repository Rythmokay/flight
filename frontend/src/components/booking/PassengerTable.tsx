import type { Booking, MealPreference } from '../../types/booking'
import { COUPON_STATUS, MEAL_PREFERENCES, PASSENGER_TYPES } from '../../utils/constants'
import { formatTicketNumber, passengerName } from '../../utils/format'
import styles from './PassengerTable.module.css'

export default function PassengerTable({ booking }: { booking: Booking }) {
  const segments = booking.segments
  const mealLabel = (code: MealPreference) => MEAL_PREFERENCES.find((meal) => meal.value === code)?.label

  return (
    <div className={styles.wrapper}>
      <table className={styles.table}>
        <thead>
          <tr>
            <th scope="col">Passenger</th>
            <th scope="col">E-ticket number</th>
            {segments.map((segment) => (
              <th scope="col" key={segment.segmentId}>
                {segment.flight.origin.iataCode}-{segment.flight.destination.iataCode} seat
              </th>
            ))}
            <th scope="col">Requests</th>
          </tr>
        </thead>
        <tbody>
          {booking.passengers.map((passenger) => (
            <tr key={passenger.id}>
              <td>
                <strong>{passengerName(passenger)}</strong>
                <span className={styles.sub}>
                  {PASSENGER_TYPES[passenger.type].label}
                  {passenger.frequentFlyerNumber && ` · ${passenger.frequentFlyerNumber}`}
                </span>
              </td>
              <td className="tabular">{passenger.ticketNumber ? formatTicketNumber(passenger.ticketNumber) : <span className={styles.muted}>Issued on payment</span>}</td>
              {segments.map((segment) => {
                const coupon = passenger.coupons.find((coupon) => coupon.segmentId === segment.segmentId)
                return (
                  <td key={segment.segmentId}>
                    {passenger.type === 'INF' ? (
                      <span className={styles.muted}>On lap</span>
                    ) : (
                      <>
                        {coupon?.seatNumber ? <strong>{coupon.seatNumber}</strong> : <span className={styles.muted}>At check-in</span>}
                        {coupon && <span className={styles.sub}>{COUPON_STATUS[coupon.status]}</span>}
                      </>
                    )}
                  </td>
                )
              })}
              <td>
                <span className={styles.sub}>
                  {[passenger.mealPreference !== 'STANDARD' && mealLabel(passenger.mealPreference), passenger.specialAssistance !== 'NONE' && passenger.specialAssistance]
                    .filter(Boolean)
                    .join(', ') || '-'}
                </span>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
