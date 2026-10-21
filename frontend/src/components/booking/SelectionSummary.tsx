import type { PassengerType } from '../../types/common'
import type { FareSelection, FlightSearch } from '../../types/flight'
import { PASSENGER_TYPES } from '../../utils/constants'
import Card from '../ui/Card'
import PriceLines, { type PriceLine } from './PriceLines'
import SegmentSummary from './SegmentSummary'

interface SelectionSummaryProps {
  search: FlightSearch
  outbound: FareSelection | null
  inbound: FareSelection | null
  currency?: string
}

const PASSENGER_TYPE_ORDER: PassengerType[] = ['ADT', 'CHD', 'INF']

/** Sidebar summary built from the selected fares, before the booking exists. */
export default function SelectionSummary({ search, outbound, inbound, currency = 'INR' }: SelectionSummaryProps) {
  const selections = [outbound, inbound].filter((selection): selection is FareSelection => selection !== null)
  const passengerCounts: Record<PassengerType, number> = {
    ADT: search.adults,
    CHD: search.children,
    INF: search.infants,
  }

  // Add up base fare and taxes for each passenger type across all selected flights.
  const lines: PriceLine[] = []
  for (const type of PASSENGER_TYPE_ORDER) {
    const count = passengerCounts[type]
    if (count === 0) continue

    let baseFare = 0
    let taxes = 0
    for (const selection of selections) {
      const price = selection.fare.breakdown.find((line) => line.passengerType === type)
      if (price) {
        baseFare += price.baseFare * count
        taxes += price.taxes * count
      }
    }

    const label = PASSENGER_TYPES[type].label
    lines.push({ label: `${label} x ${count} - base fare`, amount: baseFare })
    lines.push({ label: `${label} taxes, fees and charges`, amount: taxes, muted: true })
  }

  const total = selections.reduce((sum, selection) => sum + selection.fare.totalForAllPassengers, 0)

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
