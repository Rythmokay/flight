import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { ArrowLeftRight, Search } from 'lucide-react'
import { airportApi } from '../../api/airportApi'
import type { Airport } from '../../types/airport'
import type { Option } from '../../types/common'
import type { CabinClass, FlightSearch, TripType } from '../../types/flight'
import { addDays, todayIso } from '../../utils/format'
import { searchToQuery } from '../../utils/searchParams'
import Button from '../ui/Button'
import AirportPicker from './AirportPicker'
import PassengerPicker from './PassengerPicker'
import styles from './FlightSearchForm.module.css'

const SCHEDULE_DAYS_AHEAD = 45

const defaultSearch = (): FlightSearch => ({
  tripType: 'ROUND_TRIP',
  origin: 'DEL',
  destination: 'BOM',
  departureDate: addDays(todayIso(), 7),
  returnDate: addDays(todayIso(), 10),
  adults: 1,
  children: 0,
  infants: 0,
  cabin: 'ECONOMY',
})

interface FlightSearchFormProps {
  initial?: FlightSearch
  compact?: boolean
}

const TRIP_TYPES: Option<TripType>[] = [
  { value: 'ROUND_TRIP', label: 'Return' },
  { value: 'ONE_WAY', label: 'One way' },
]

export default function FlightSearchForm({ initial, compact = false }: FlightSearchFormProps) {
  const navigate = useNavigate()
  const start = initial || defaultSearch()
  const [tripType, setTripType] = useState<TripType>(start.tripType)
  const [origin, setOrigin] = useState<Airport | null>(null)
  const [destination, setDestination] = useState<Airport | null>(null)
  const [departureDate, setDepartureDate] = useState(start.departureDate)
  const [returnDate, setReturnDate] = useState(start.returnDate || addDays(start.departureDate, 3))
  const [passengers, setPassengers] = useState({
    adults: start.adults,
    children: start.children,
    infants: start.infants,
    cabin: start.cabin as CabinClass,
  })
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [servedCodes, setServedCodes] = useState<Set<string> | null>(null)

  useEffect(() => {
    airportApi
      .list()
      .then((airports) => {
        setOrigin(airports.find((airport) => airport.iataCode === start.origin) || null)
        setDestination(airports.find((airport) => airport.iataCode === start.destination) || null)
      })
      .catch(() => {})
    // Only resolve the initial airports once.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    if (!origin) return
    let cancelled = false
    airportApi
      .destinations(origin.iataCode)
      .then((airports) => {
        if (cancelled) return
        const codes = new Set(airports.map((airport) => airport.iataCode))
        setServedCodes(codes)
        setDestination((current) => (current && !codes.has(current.iataCode) ? null : current))
      })
      .catch(() => !cancelled && setServedCodes(null))
    return () => {
      cancelled = true
    }
  }, [origin])

  const today = todayIso()
  const lastBookable = addDays(today, SCHEDULE_DAYS_AHEAD)

  const swap = () => {
    setOrigin(destination)
    setDestination(origin)
  }

  const onDepartureChange = (value: string) => {
    setDepartureDate(value)
    if (returnDate && value > returnDate) setReturnDate(value)
  }

  const validate = () => {
    const next: Record<string, string> = {}
    if (!origin) next.origin = 'Select where you are flying from'
    if (!destination) next.destination = 'Select where you are flying to'
    if (origin && destination && origin.iataCode === destination.iataCode) {
      next.destination = 'Choose a different destination'
    }
    if (!departureDate) next.departureDate = 'Select a date'
    if (tripType === 'ROUND_TRIP' && (!returnDate || returnDate < departureDate)) {
      next.returnDate = 'Return must be on or after departure'
    }
    setErrors(next)
    return Object.keys(next).length === 0
  }

  const onSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    if (!validate() || !origin || !destination) return
    const search: FlightSearch = {
      tripType,
      origin: origin.iataCode,
      destination: destination.iataCode,
      departureDate,
      returnDate: tripType === 'ROUND_TRIP' ? returnDate : null,
      ...passengers,
    }
    navigate(`/flights?${searchToQuery(search)}`)
  }

  return (
    <form className={`${styles.form} ${compact ? styles.compact : ''}`} onSubmit={onSubmit} noValidate>
      <div className={styles.tripTypes} role="radiogroup" aria-label="Trip type">
        {TRIP_TYPES.map(({ value, label }) => (
          <label key={value} className={`${styles.tripType} ${tripType === value ? styles.tripTypeActive : ''}`}>
            <input
              type="radio"
              name="tripType"
              value={value}
              checked={tripType === value}
              onChange={() => setTripType(value)}
            />
            {label}
          </label>
        ))}
      </div>

      <div className={styles.routeRow}>
        <AirportPicker
          label="From"
          direction="from"
          value={origin}
          onChange={setOrigin}
          error={errors.origin}
          exclude={destination?.iataCode}
        />
        <button type="button" className={styles.swap} onClick={swap} aria-label="Swap origin and destination">
          <ArrowLeftRight size={16} />
        </button>
        <AirportPicker
          label="To"
          direction="to"
          value={destination}
          onChange={setDestination}
          error={errors.destination}
          exclude={origin?.iataCode}
          allowedCodes={servedCodes ?? undefined}
        />
      </div>

      <div className={styles.detailsRow}>
        <div className={styles.dateField}>
          <label htmlFor="departureDate">Depart</label>
          <input
            id="departureDate"
            type="date"
            value={departureDate}
            min={today}
            max={lastBookable}
            onChange={(event) => onDepartureChange(event.target.value)}
            aria-invalid={Boolean(errors.departureDate)}
          />
          {errors.departureDate && <span className={styles.fieldError}>{errors.departureDate}</span>}
        </div>

        <div className={styles.dateField}>
          <label htmlFor="returnDate">Return</label>
          {tripType === 'ROUND_TRIP' ? (
            <input
              id="returnDate"
              type="date"
              value={returnDate}
              min={departureDate}
              max={lastBookable}
              onChange={(event) => setReturnDate(event.target.value)}
              aria-invalid={Boolean(errors.returnDate)}
            />
          ) : (
            <button type="button" className={styles.addReturn} onClick={() => setTripType('ROUND_TRIP')}>
              + Add return
            </button>
          )}
          {errors.returnDate && <span className={styles.fieldError}>{errors.returnDate}</span>}
        </div>

        <PassengerPicker {...passengers} onChange={setPassengers} />

        <Button type="submit" size="lg" icon={Search} className={styles.submit}>
          {compact ? 'Update' : 'Search'}
        </Button>
      </div>
    </form>
  )
}
