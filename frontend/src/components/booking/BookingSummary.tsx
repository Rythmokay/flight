import type { Booking } from '../../types/booking'
import Card from '../ui/Card'
import PriceLines from './PriceLines'
import SegmentSummary from './SegmentSummary'
import styles from './BookingSummary.module.css'

/** Sidebar summary of a created booking with its running total. */
export default function BookingSummary({ booking, title = 'Booking summary' }: { booking: Booking; title?: string }) {
  return (
    <Card title={title} subtitle={`Booking reference ${booking.pnr}`}>
      {booking.segments.map((segment) => (
        <SegmentSummary
          key={segment.segmentId}
          label={segment.direction === 'OUTBOUND' ? 'Outbound' : 'Return'}
          flight={segment.flight}
          fareName={segment.fareName}
        />
      ))}
      <p className={styles.passengers}>
        {booking.passengers.map((passenger) => `${passenger.firstName} ${passenger.lastName}`).join(', ')}
      </p>
      <PriceLines
        currency={booking.currency}
        lines={[
          { label: 'Base fare', amount: booking.baseFareTotal, always: true },
          { label: 'Taxes, fees and charges', amount: booking.taxTotal, always: true },
          { label: 'Seat selection', amount: booking.seatChargeTotal },
        ]}
        total={booking.totalAmount}
        totalLabel="Total to pay"
      />
    </Card>
  )
}
