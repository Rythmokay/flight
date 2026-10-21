import { useEffect, useState } from 'react'
import { flightApi } from '../../api/flightApi'
import type { CabinClass, LowFareDay } from '../../types/flight'
import { formatDate, formatMoney, todayIso } from '../../utils/format'
import styles from './DateRibbon.module.css'

interface DateRibbonProps {
  origin: string
  destination: string
  date: string
  cabin: CabinClass
  currency: string
  onChange: (date: string) => void
  minDate?: string
}

/** Lowest fare for the days either side of the selected date. */
export default function DateRibbon({ origin, destination, date, cabin, currency, onChange, minDate }: DateRibbonProps) {
  const [days, setDays] = useState<LowFareDay[]>([])

  useEffect(() => {
    let cancelled = false
    flightApi
      .lowFares({ origin, destination, date, cabin })
      .then((data) => !cancelled && setDays(data))
      .catch(() => !cancelled && setDays([]))
    return () => {
      cancelled = true
    }
  }, [origin, destination, date, cabin])

  if (days.length === 0) return null
  const earliest = minDate || todayIso()

  return (
    <div className={styles.ribbon} role="tablist" aria-label="Choose a different date">
      {days.map((day) => {
        const active = day.date === date
        const disabled = day.date < earliest || day.lowestAdultFare === null
        return (
          <button
            key={day.date}
            type="button"
            role="tab"
            aria-selected={active}
            disabled={disabled && !active}
            className={`${styles.day} ${active ? styles.active : ''}`}
            onClick={() => onChange(day.date)}
          >
            <span className={styles.date}>{formatDate(day.date, { weekday: 'short', day: 'numeric', month: 'short' })}</span>
            <span className={`${styles.fare} tabular`}>
              {day.lowestAdultFare !== null ? formatMoney(day.lowestAdultFare, currency) : 'No flights'}
            </span>
          </button>
        )
      })}
    </div>
  )
}
