import { Check } from 'lucide-react'
import type { FareOption } from '../../types/flight'
import { formatMoney } from '../../utils/format'
import Button from '../ui/Button'
import FareFeatures from './FareFeatures'
import styles from './FareFamilyPanel.module.css'

interface FareFamilyPanelProps {
  fares: FareOption[]
  currency: string
  selectedFareId?: number | null
  onSelect: (fare: FareOption) => void
  passengerCount: number
}

export default function FareFamilyPanel({ fares, currency, selectedFareId, onSelect, passengerCount }: FareFamilyPanelProps) {
  return (
    <div className={styles.panel}>
      {fares.map((fare) => {
        const selected = fare.fareId === selectedFareId
        return (
          <article
            key={fare.fareId}
            className={`${styles.fare} ${selected ? styles.selected : ''} ${!fare.available ? styles.soldOut : ''}`}
          >
            <header className={styles.header}>
              <div>
                <h4 className={styles.name}>{fare.displayName}</h4>
                <span className={styles.rbd}>Booking class {fare.bookingClass}</span>
              </div>
              {fare.available && fare.seatsRemaining <= 5 && (
                <span className={styles.scarcity}>
                  {fare.seatsRemaining} {fare.seatsRemaining === 1 ? 'seat' : 'seats'} left
                </span>
              )}
            </header>

            <div className={styles.price}>
              <span className={`${styles.amount} tabular`}>{formatMoney(fare.adultFare, currency)}</span>
              <span className={styles.per}>per adult, incl. taxes</span>
            </div>

            <FareFeatures rules={fare.rules} miles={fare.milesEarned} currency={currency} />

            <div className={styles.footer}>
              {passengerCount > 1 && fare.available && (
                <p className={styles.total}>
                  Total for {passengerCount} passengers: <strong>{formatMoney(fare.totalForAllPassengers, currency)}</strong>
                </p>
              )}
              <Button
                variant={selected ? 'primary' : 'secondary'}
                fullWidth
                disabled={!fare.available}
                icon={selected ? Check : undefined}
                onClick={() => onSelect(fare)}
              >
                {!fare.available ? 'Sold out' : selected ? 'Selected' : `Select ${fare.displayName}`}
              </Button>
            </div>
          </article>
        )
      })}
    </div>
  )
}
