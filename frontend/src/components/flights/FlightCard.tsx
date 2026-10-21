import { ChevronDown, ChevronUp, Plane } from 'lucide-react'
import type { FareOption, FlightOption } from '../../types/flight'
import { formatMoney } from '../../utils/format'
import FlightTimeline from './FlightTimeline'
import FareFamilyPanel from './FareFamilyPanel'
import styles from './FlightCard.module.css'

interface FlightCardProps {
  option: FlightOption
  currency: string
  expanded: boolean
  onToggle: () => void
  selectedFareId?: number | null
  onSelectFare: (fare: FareOption) => void
  passengerCount: number
}

export default function FlightCard({
  option,
  currency,
  expanded,
  onToggle,
  selectedFareId,
  onSelectFare,
  passengerCount,
}: FlightCardProps) {
  const { flight, fares, lowestAdultFare } = option
  const soldOut = lowestAdultFare === null
  const selectedFare = fares.find((fare) => fare.fareId === selectedFareId)

  return (
    <article className={`${styles.card} ${selectedFare ? styles.hasSelection : ''}`}>
      <div className={styles.summary}>
        <div className={styles.flightInfo}>
          <FlightTimeline flight={flight} />
          <div className={styles.meta}>
            <span className={styles.flightNumber}>
              <Plane size={14} aria-hidden /> {flight.flightNumber}
            </span>
            <span>{flight.aircraft}</span>
            <span>Operated by {flight.operatingCarrier}</span>
          </div>
        </div>

        <button
          type="button"
          className={`${styles.priceButton} ${expanded ? styles.priceButtonOpen : ''}`}
          onClick={onToggle}
          disabled={soldOut}
          aria-expanded={expanded}
        >
          {soldOut ? (
            <span className={styles.soldOut}>Sold out</span>
          ) : selectedFare ? (
            <>
              <span className={styles.from}>{selectedFare.displayName} selected</span>
              <span className={`${styles.price} tabular`}>{formatMoney(selectedFare.adultFare, currency)}</span>
            </>
          ) : (
            <>
              <span className={styles.from}>From</span>
              <span className={`${styles.price} tabular`}>{formatMoney(lowestAdultFare, currency)}</span>
              <span className={styles.perAdult}>per adult</span>
            </>
          )}
          {!soldOut && (expanded ? <ChevronUp size={18} /> : <ChevronDown size={18} />)}
        </button>
      </div>

      {expanded && (
        <FareFamilyPanel
          fares={fares}
          currency={currency}
          selectedFareId={selectedFareId}
          onSelect={(fare) => onSelectFare(fare)}
          passengerCount={passengerCount}
        />
      )}
    </article>
  )
}
