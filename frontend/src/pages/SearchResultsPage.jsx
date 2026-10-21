import { useEffect, useMemo, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { PlaneTakeoff, SlidersHorizontal } from 'lucide-react'
import { flightApi } from '../api/flightApi'
import BookingStepper from '../components/layout/BookingStepper'
import DateRibbon from '../components/flights/DateRibbon'
import FlightCard from '../components/flights/FlightCard'
import ResultsToolbar from '../components/flights/ResultsToolbar'
import SelectionBar from '../components/flights/SelectionBar'
import FlightSearchForm from '../components/search/FlightSearchForm'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import EmptyState from '../components/ui/EmptyState'
import PageLoader from '../components/ui/PageLoader'
import { useBookingFlow } from '../context/BookingFlowContext'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { CABINS } from '../utils/constants'
import { parseApiError } from '../utils/errors'
import { applyFilters } from '../utils/flightFilters'
import { formatDate, pluralize } from '../utils/format'
import { queryToSearch, searchToQuery, toApiParams } from '../utils/searchParams'
import styles from './SearchResultsPage.module.css'

const MIN_STAY_MS = 2 * 60 * 60 * 1000

export default function SearchResultsPage() {
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const search = useMemo(() => queryToSearch(params), [params])
  const { outbound, inbound, startSearch, selectFare } = useBookingFlow()

  const [results, setResults] = useState(null)
  const [error, setError] = useState(null)
  const [loading, setLoading] = useState(true)
  const [leg, setLeg] = useState('outbound')
  const [expanded, setExpanded] = useState(null)
  const [sort, setSort] = useState('departure')
  const [windows, setWindows] = useState([])
  const [modifying, setModifying] = useState(false)
  const [selectionError, setSelectionError] = useState(null)

  useDocumentTitle(search ? `${search.origin} to ${search.destination}` : 'Search flights')

  useEffect(() => {
    if (!search) return
    startSearch(search)
    let cancelled = false
    setLoading(true)
    setError(null)
    setModifying(false)
    flightApi
      .search(toApiParams(search))
      .then((data) => !cancelled && setResults(data))
      .catch((e) => !cancelled && setError(parseApiError(e)))
      .finally(() => !cancelled && setLoading(false))
    return () => {
      cancelled = true
    }
  }, [search, startSearch])

  if (!search) {
    return (
      <div className={`container ${styles.page}`}>
        <FlightSearchForm />
      </div>
    )
  }

  const roundTrip = search.tripType === 'ROUND_TRIP'
  const passengerCount = search.adults + search.children + search.infants
  const activeOptions = results ? (leg === 'outbound' ? results.outbound : results.inbound) : []
  const visible = applyFilters(activeOptions, { sort, windows })
  const activeSelection = leg === 'outbound' ? outbound : inbound
  const legOrigin = leg === 'outbound' ? search.origin : search.destination
  const legDestination = leg === 'outbound' ? search.destination : search.origin
  const legDate = leg === 'outbound' ? search.departureDate : search.returnDate

  const changeDate = (date) => {
    const next = { ...search }
    if (leg === 'outbound') {
      next.departureDate = date
      if (roundTrip && next.returnDate < date) next.returnDate = date
    } else {
      next.returnDate = date
    }
    navigate(`/flights?${searchToQuery(next)}`)
  }

  const onSelectFare = (option, fare) => {
    setSelectionError(null)
    const selection = { flight: option.flight, fare }
    if (leg === 'inbound' && outbound) {
      const gap = new Date(option.flight.departureUtc) - new Date(outbound.flight.arrivalUtc)
      if (gap < MIN_STAY_MS) {
        setSelectionError('Your return flight must depart at least 2 hours after your outbound flight lands.')
        return
      }
    }
    selectFare(leg, selection)
    setExpanded(null)
    if (leg === 'outbound' && roundTrip) {
      if (inbound) {
        const gap = new Date(inbound.flight.departureUtc) - new Date(option.flight.arrivalUtc)
        if (gap < MIN_STAY_MS) selectFare('inbound', null)
      }
      setLeg('inbound')
      window.scrollTo({ top: 0, behavior: 'smooth' })
    }
  }

  const ready = Boolean(outbound && (!roundTrip || inbound))
  const cabinLabel = CABINS.find((c) => c.value === search.cabin)?.label

  return (
    <>
      <BookingStepper current="Flights" />

      <div className={styles.summaryBand}>
        <div className={`container ${styles.summaryInner}`}>
          <div>
            <h1 className={styles.title}>
              {results ? `${results.origin.city} to ${results.destination.city}` : `${search.origin} to ${search.destination}`}
            </h1>
            <p className={styles.subtitle}>
              {formatDate(search.departureDate)}
              {roundTrip && ` - ${formatDate(search.returnDate)}`} · {pluralize(passengerCount, 'passenger')} · {cabinLabel}
            </p>
          </div>
          <Button variant="secondary" icon={SlidersHorizontal} onClick={() => setModifying((m) => !m)}>
            {modifying ? 'Close' : 'Modify search'}
          </Button>
        </div>
        {modifying && (
          <div className={`container ${styles.modify}`}>
            <FlightSearchForm initial={search} compact key={params.toString()} />
          </div>
        )}
      </div>

      <div className={`container ${styles.page}`}>
        {roundTrip && (
          <div className={styles.legTabs} role="tablist">
            {[
              ['outbound', '1', 'Select outbound', `${search.origin} to ${search.destination}`, outbound],
              ['inbound', '2', 'Select return', `${search.destination} to ${search.origin}`, inbound],
            ].map(([key, number, label, route, selection]) => (
              <button
                key={key}
                type="button"
                role="tab"
                aria-selected={leg === key}
                className={`${styles.legTab} ${leg === key ? styles.legTabActive : ''}`}
                onClick={() => {
                  setLeg(key)
                  setExpanded(null)
                  setSelectionError(null)
                }}
              >
                <span className={styles.legNumber}>{number}</span>
                <span>
                  <strong>{label}</strong>
                  <span className={styles.legRoute}>
                    {route}
                    {selection && ` · ${selection.flight.flightNumber} ${selection.fare.displayName}`}
                  </span>
                </span>
              </button>
            ))}
          </div>
        )}

        <DateRibbon
          origin={legOrigin}
          destination={legDestination}
          date={legDate}
          cabin={search.cabin}
          currency={results?.currency}
          onChange={changeDate}
          minDate={leg === 'inbound' ? search.departureDate : undefined}
        />

        {loading && <PageLoader message="Finding the best fares for you" />}
        {error && <Alert tone="danger" title="We couldn't complete your search">{error.message}</Alert>}
        {selectionError && <Alert tone="warning">{selectionError}</Alert>}

        {!loading && results && (
          <>
            {activeOptions.length > 0 && <ResultsToolbar
              count={visible.length}
              sort={sort}
              windows={windows}
              onSortChange={setSort}
              onWindowsChange={setWindows}
            />}
            {visible.length === 0 ? (
              <EmptyState
                icon={PlaneTakeoff}
                title="No flights match your search"
                description={
                  activeOptions.length === 0
                    ? 'We do not have any bookable flights on this date. Try another day from the ribbon above.'
                    : 'Try removing some departure time filters.'
                }
              />
            ) : (
              <div className={styles.list}>
                {visible.map((option) => (
                  <FlightCard
                    key={option.flight.flightId}
                    option={option}
                    currency={results.currency}
                    passengerCount={passengerCount}
                    expanded={expanded === option.flight.flightId}
                    onToggle={() => setExpanded((id) => (id === option.flight.flightId ? null : option.flight.flightId))}
                    selectedFareId={activeSelection?.flight.flightId === option.flight.flightId ? activeSelection.fare.fareId : null}
                    onSelectFare={(fare) => onSelectFare(option, fare)}
                  />
                ))}
              </div>
            )}
            <p className={styles.footnote}>
              Fares shown are per adult and include all taxes, fees and charges. Child fares are 90% of the adult base fare; infants
              travelling on a lap pay 10%.
            </p>
          </>
        )}
      </div>

      <SelectionBar
        roundTrip={roundTrip}
        outbound={outbound}
        inbound={inbound}
        currency={results?.currency}
        ready={ready}
        onContinue={() => navigate('/booking/passengers')}
      />
    </>
  )
}
