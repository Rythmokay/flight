import { PASSENGER_TYPES } from '../../utils/constants'
import Card from '../ui/Card'
import PriceLines from './PriceLines'
import SegmentSummary from './SegmentSummary'

/** Sidebar summary built from the selected fares, before the booking exists. */
export default function SelectionSummary({ search, outbound, inbound, currency = 'INR' }) {
  const selections = [outbound, inbound].filter(Boolean)
  const counts = { ADT: search.adults, CHD: search.children, INF: search.infants }

  const perType = {}
  selections.forEach(({ fare }) => {
    fare.breakdown.forEach((line) => {
      const count = counts[line.passengerType]
      const entry = perType[line.passengerType] || { base: 0, taxes: 0 }
      entry.base += Number(line.baseFare) * count
      entry.taxes += Number(line.taxes) * count
      perType[line.passengerType] = entry
    })
  })

  const lines = Object.entries(perType).flatMap(([type, amounts]) => [
    { label: `${PASSENGER_TYPES[type].label} x ${counts[type]} - base fare`, amount: amounts.base },
    { label: `${PASSENGER_TYPES[type].label} taxes, fees and charges`, amount: amounts.taxes, muted: true },
  ])
  const total = selections.reduce((sum, s) => sum + Number(s.fare.totalForAllPassengers), 0)

  return (
    <Card title="Your trip">
      {outbound && <SegmentSummary label="Outbound" flight={outbound.flight} fareName={outbound.fare.displayName} />}
      {inbound && <SegmentSummary label="Return" flight={inbound.flight} fareName={inbound.fare.displayName} />}
      <div style={{ marginTop: 'var(--space-4)' }}>
        <PriceLines lines={lines} total={total} totalLabel="Total fare" currency={currency} />
      </div>
    </Card>
  )
}
