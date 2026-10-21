import { useState, type FormEvent } from 'react'
import type { FlightStatusParams } from '../api/flightApi'
import type { Airport } from '../types/airport'
import type { FlightStatusResult } from '../types/flight'
import { Search } from 'lucide-react'
import { flightApi } from '../api/flightApi'
import PageHeader from '../components/layout/PageHeader'
import AirportPicker from '../components/search/AirportPicker'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import EmptyState from '../components/ui/EmptyState'
import SelectField from '../components/ui/SelectField'
import TextField from '../components/ui/TextField'
import { FlightStatusBadge } from '../components/ui/StatusBadge'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { parseApiError } from '../utils/errors'
import { addDays, formatDate, formatTime, todayIso } from '../utils/format'
import styles from './FlightStatusPage.module.css'

type SearchMode = 'number' | 'route'

const SEARCH_MODES: { value: SearchMode; label: string }[] = [
  { value: 'number', label: 'Flight number' },
  { value: 'route', label: 'Route' },
]

/** Flight status covers yesterday, today and tomorrow. */
const dateOptions = () => {
  const today = todayIso()
  return [
    { value: addDays(today, -1), label: `Yesterday, ${formatDate(addDays(today, -1), { day: 'numeric', month: 'short' })}` },
    { value: today, label: `Today, ${formatDate(today, { day: 'numeric', month: 'short' })}` },
    { value: addDays(today, 1), label: `Tomorrow, ${formatDate(addDays(today, 1), { day: 'numeric', month: 'short' })}` },
  ]
}

export default function FlightStatusPage() {
  useDocumentTitle('Flight status')
  /** Search by flight number ("AX 101") or by route (from + to). */
  const [mode, setMode] = useState<SearchMode>('number')
  const [flightNumber, setFlightNumber] = useState('')
  const [origin, setOrigin] = useState<Airport | null>(null)
  const [destination, setDestination] = useState<Airport | null>(null)
  const [date, setDate] = useState(todayIso())
  const [results, setResults] = useState<FlightStatusResult[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault()
    setError(null)
    if (mode === 'number' && !/^[A-Za-z]{2}\s?\d{1,4}$/.test(flightNumber.trim())) {
      setError('Enter a flight number such as AX 101')
      return
    }
    let params: FlightStatusParams
    if (mode === 'number') {
      params = { flightNumber: flightNumber.trim(), date }
    } else {
      if (!origin || !destination) {
        setError('Select both departure and arrival airports')
        return
      }
      params = { origin: origin.iataCode, destination: destination.iataCode, date }
    }

    setLoading(true)
    try {
      setResults(await flightApi.status(params))
    } catch (err) {
      setResults(null)
      setError(parseApiError(err).message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <>
      <PageHeader eyebrow="Flight status" title="Arrivals and departures" description="Live status for Rythm Airways flights operating yesterday, today and tomorrow." />
      <div className={`container ${styles.page}`}>
        <form className={styles.form} onSubmit={onSubmit} noValidate>
          <div className={styles.modes} role="tablist">
            {SEARCH_MODES.map(({ value, label }) => (
              <button
                key={value}
                type="button"
                role="tab"
                aria-selected={mode === value}
                className={`${styles.mode} ${mode === value ? styles.modeActive : ''}`}
                onClick={() => setMode(value)}
              >
                {label}
              </button>
            ))}
          </div>
          <div className={styles.fields}>
            {mode === 'number' ? (
              <TextField label="Flight number" placeholder="AX 101" value={flightNumber} onChange={(event) => setFlightNumber(event.target.value.toUpperCase())} />
            ) : (
              <div className={styles.route}>
                <AirportPicker label="From" direction="from" value={origin} onChange={setOrigin} exclude={destination?.iataCode} />
                <AirportPicker label="To" direction="to" value={destination} onChange={setDestination} exclude={origin?.iataCode} />
              </div>
            )}
            <SelectField label="Date" value={date} onChange={(event) => setDate(event.target.value)} options={dateOptions()} />
            <Button type="submit" size="lg" icon={Search} loading={loading}>
              Check status
            </Button>
          </div>
        </form>

        {error && <Alert tone="danger">{error}</Alert>}
        {results && results.length === 0 && (
          <EmptyState icon={Search} title="No flights found" description="We don't operate this route on the selected date." />
        )}
        {results && results.length > 0 && (
          <div className={styles.results}>
            {results.map(({ flight, status, estimatedDepartureLocal, delayMinutes, remarks }) => (
              <article key={flight.flightId} className={styles.row}>
                <div className={styles.flightCol}>
                  <strong>{flight.flightNumber}</strong>
                  <span>{flight.aircraft}</span>
                </div>
                <div className={styles.point}>
                  <span className={styles.label}>Departs {flight.origin.iataCode}</span>
                  <strong className="tabular">
                    {delayMinutes > 0 ? (
                      <>
                        <s>{formatTime(flight.departureLocal)}</s> {formatTime(estimatedDepartureLocal)}
                      </>
                    ) : (
                      formatTime(flight.departureLocal)
                    )}
                  </strong>
                  <span>
                    Terminal {flight.departureTerminal} · Gate {flight.departureGate}
                  </span>
                </div>
                <div className={styles.point}>
                  <span className={styles.label}>Arrives {flight.destination.iataCode}</span>
                  <strong className="tabular">{formatTime(flight.arrivalLocal)}</strong>
                  <span>Terminal {flight.arrivalTerminal}</span>
                </div>
                <div className={styles.statusCol}>
                  <FlightStatusBadge status={status} />
                  {(status === 'DELAYED' || status === 'CANCELLED') && <span>{remarks}</span>}
                </div>
              </article>
            ))}
          </div>
        )}
      </div>
    </>
  )
}
