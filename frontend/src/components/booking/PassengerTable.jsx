import { COUPON_STATUS, MEAL_PREFERENCES, PASSENGER_TYPES } from '../../utils/constants'
import { formatTicketNumber, passengerName } from '../../utils/format'
import styles from './PassengerTable.module.css'

export default function PassengerTable({ booking }) {
  const segments = booking.segments
  const mealLabel = (code) => MEAL_PREFERENCES.find((m) => m.value === code)?.label

  return (
    <div className={styles.wrapper}>
      <table className={styles.table}>
        <thead>
          <tr>
            <th scope="col">Passenger</th>
            <th scope="col">E-ticket number</th>
            {segments.map((s) => (
              <th scope="col" key={s.segmentId}>
                {s.flight.origin.iataCode}-{s.flight.destination.iataCode} seat
              </th>
            ))}
            <th scope="col">Requests</th>
          </tr>
        </thead>
        <tbody>
          {booking.passengers.map((p) => (
            <tr key={p.id}>
              <td>
                <strong>{passengerName(p)}</strong>
                <span className={styles.sub}>
                  {PASSENGER_TYPES[p.type].label}
                  {p.frequentFlyerNumber && ` · ${p.frequentFlyerNumber}`}
                </span>
              </td>
              <td className="tabular">{p.ticketNumber ? formatTicketNumber(p.ticketNumber) : <span className={styles.muted}>Issued on payment</span>}</td>
              {segments.map((s) => {
                const coupon = p.coupons.find((c) => c.segmentId === s.segmentId)
                return (
                  <td key={s.segmentId}>
                    {p.type === 'INF' ? (
                      <span className={styles.muted}>On lap</span>
                    ) : (
                      <>
                        {coupon?.seatNumber ? <strong>{coupon.seatNumber}</strong> : <span className={styles.muted}>At check-in</span>}
                        <span className={styles.sub}>{COUPON_STATUS[coupon?.status]}</span>
                      </>
                    )}
                  </td>
                )
              })}
              <td>
                <span className={styles.sub}>
                  {[p.mealPreference !== 'STANDARD' && mealLabel(p.mealPreference), p.specialAssistance !== 'NONE' && p.specialAssistance]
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
