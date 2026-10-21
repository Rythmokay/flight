import { useEffect, useMemo, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { ArrowRight, Armchair } from 'lucide-react'
import { bookingApi } from '../api/bookingApi'
import BookingStepper from '../components/layout/BookingStepper'
import SplitLayout from '../components/layout/SplitLayout'
import BookingSummary from '../components/booking/BookingSummary'
import HoldTimer from '../components/booking/HoldTimer'
import SeatMap, { SeatLegend } from '../components/booking/SeatMap'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import Card from '../components/ui/Card'
import EmptyState from '../components/ui/EmptyState'
import PageLoader from '../components/ui/PageLoader'
import { useBooking } from '../hooks/useBooking'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { parseApiError } from '../utils/errors'
import { formatMoney } from '../utils/format'
import styles from './SeatSelectionPage.module.css'

function initialDraft(booking) {
  const draft = {}
  booking.segments.forEach((s) => {
    draft[s.segmentId] = {}
    booking.passengers.forEach((p) => {
      const coupon = p.coupons.find((c) => c.segmentId === s.segmentId)
      if (p.type !== 'INF') draft[s.segmentId][p.id] = coupon?.seatNumber || null
    })
  })
  return draft
}

const initials = (p) => `${p.firstName.charAt(0)}${p.lastName.charAt(0)}`.toUpperCase()

export default function SeatSelectionPage() {
  useDocumentTitle('Choose your seats')
  const { pnr } = useParams()
  const navigate = useNavigate()
  const { booking, error, loading, lastName } = useBooking(pnr)

  const [segmentId, setSegmentId] = useState(null)
  const [activePassengerId, setActivePassengerId] = useState(null)
  const [draft, setDraft] = useState(null)
  const [seatMaps, setSeatMaps] = useState({})
  const [mapError, setMapError] = useState(null)
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState(null)
  const [expired, setExpired] = useState(false)

  const seated = useMemo(() => booking?.passengers.filter((p) => p.type !== 'INF') || [], [booking])

  useEffect(() => {
    if (!booking) return
    setDraft(initialDraft(booking))
    setSegmentId((id) => id ?? booking.segments[0].segmentId)
    setActivePassengerId((id) => id ?? booking.passengers.find((p) => p.type !== 'INF')?.id)
  }, [booking])

  useEffect(() => {
    if (!booking || !segmentId || seatMaps[segmentId]) return
    bookingApi
      .seatMap(pnr, segmentId, lastName)
      .then((map) => setSeatMaps((maps) => ({ ...maps, [segmentId]: map })))
      .catch((e) => setMapError(parseApiError(e).message))
  }, [booking, segmentId, seatMaps, pnr, lastName])

  if (loading) return <PageLoader />
  if (error) {
    return (
      <div className="container">
        <EmptyState icon={Armchair} title="Booking not available" description={error.message} action={<Button to="/manage-booking">Find a booking</Button>} />
      </div>
    )
  }
  if (!booking.actions.canSelectSeats) {
    return (
      <div className="container">
        <EmptyState
          icon={Armchair}
          title="Seat selection is closed"
          description="Seats can no longer be changed online for this booking."
          action={<Button to={`/trips/${pnr}`}>View booking</Button>}
        />
      </div>
    )
  }
  if (!draft) return <PageLoader />

  const ticketed = booking.status === 'CONFIRMED'
  const seatMap = seatMaps[segmentId]
  const segment = booking.segments.find((s) => s.segmentId === segmentId)
  const segmentDraft = draft[segmentId]
  const activePassenger = seated.find((p) => p.id === activePassengerId)
  const allSeats = seatMap ? seatMap.rows.flatMap((r) => r.seats) : []
  const seatByNumber = Object.fromEntries(allSeats.map((s) => [s.seatNumber, s]))

  const occupants = {}
  seated.forEach((p) => {
    const seat = segmentDraft[p.id]
    if (seat) occupants[seat] = initials(p)
  })

  const paidSeatCharge = (passengerId) => {
    const p = booking.passengers.find((x) => x.id === passengerId)
    return Number(p.coupons.find((c) => c.segmentId === segmentId)?.seatCharge || 0)
  }

  const carriesInfant = (passengerId) => booking.passengers.some((p) => p.accompanyingAdultId === passengerId)

  const blockedReasonFor = (seat) => {
    if (!activePassenger) return 'Select a passenger first'
    if (seat.exitRow && (activePassenger.type !== 'ADT' || carriesInfant(activePassenger.id) || activePassenger.specialAssistance !== 'NONE')) {
      return 'Exit row seats are for adults without an infant who can assist in an emergency'
    }
    if (ticketed && Number(seat.price) > paidSeatCharge(activePassenger.id)) {
      return 'Chargeable seats can only be purchased before payment'
    }
    return null
  }

  const selectSeat = (seat) => {
    if (occupants[seat.seatNumber]) return
    const nextSegmentDraft = { ...segmentDraft, [activePassengerId]: seat.seatNumber }
    setDraft({ ...draft, [segmentId]: nextSegmentDraft })
    const nextPassenger = seated.find((p) => !nextSegmentDraft[p.id])
    if (nextPassenger) setActivePassengerId(nextPassenger.id)
  }

  const clearSeat = (passengerId) => setDraft({ ...draft, [segmentId]: { ...segmentDraft, [passengerId]: null } })

  const draftCharges = ticketed
    ? 0
    : Object.entries(draft).reduce((sum, [segId, seats]) => {
        const map = seatMaps[segId]
        if (!map) {
          const seg = booking.passengers.flatMap((p) => p.coupons.filter((c) => String(c.segmentId) === String(segId)))
          return sum + seg.reduce((s, c) => s + Number(c.seatCharge || 0), 0)
        }
        const lookup = Object.fromEntries(map.rows.flatMap((r) => r.seats).map((s) => [s.seatNumber, Number(s.price)]))
        return sum + Object.values(seats).reduce((s, seat) => s + (seat ? lookup[seat] || 0 : 0), 0)
      }, 0)

  const save = async () => {
    setSaving(true)
    setSaveError(null)
    const assignments = Object.entries(draft).flatMap(([segId, seats]) =>
      Object.entries(seats).map(([passengerId, seatNumber]) => ({
        passengerId: Number(passengerId),
        segmentId: Number(segId),
        seatNumber,
      })),
    )
    try {
      await bookingApi.assignSeats(pnr, assignments, lastName)
      navigate(ticketed ? `/trips/${pnr}` : `/booking/${pnr}/payment`)
    } catch (e) {
      setSaveError(parseApiError(e).message)
      setSeatMaps({})
    } finally {
      setSaving(false)
    }
  }

  return (
    <>
      {!ticketed && <BookingStepper current="Seats" />}
      <SplitLayout
        aside={
          <>
            {!ticketed && <HoldTimer expiresAt={booking.holdExpiresAt} onExpire={() => setExpired(true)} />}
            <BookingSummary booking={{ ...booking, seatChargeTotal: draftCharges, totalAmount: Number(booking.baseFareTotal) + Number(booking.taxTotal) + draftCharges }} />
          </>
        }
      >
        <header className={styles.header}>
          <div>
            <h1 className={styles.title}>Choose your seats</h1>
            <p className={styles.subtitle}>
              {ticketed
                ? 'Change to any seat included in your fare.'
                : 'Choose now, or skip and we will assign seats free of charge at check-in.'}
            </p>
          </div>
        </header>

        {expired && <Alert tone="danger" title="Your seat hold has expired">Please start a new search to book these flights.</Alert>}
        {saveError && <Alert tone="danger">{saveError}</Alert>}
        {mapError && <Alert tone="danger">{mapError}</Alert>}

        {booking.segments.length > 1 && (
          <div className={styles.segmentTabs} role="tablist">
            {booking.segments.map((s) => (
              <button
                key={s.segmentId}
                type="button"
                role="tab"
                aria-selected={s.segmentId === segmentId}
                className={`${styles.segmentTab} ${s.segmentId === segmentId ? styles.segmentTabActive : ''}`}
                onClick={() => setSegmentId(s.segmentId)}
              >
                <strong>
                  {s.flight.origin.iataCode} → {s.flight.destination.iataCode}
                </strong>
                <span>
                  {s.flight.flightNumber} · {s.fareName}
                </span>
              </button>
            ))}
          </div>
        )}

        <Card padded={false}>
          <div className={styles.passengers}>
            {seated.map((p) => {
              const seat = segmentDraft[p.id]
              const price = seat && seatByNumber[seat] ? Number(seatByNumber[seat].price) : 0
              return (
                <div key={p.id} className={`${styles.passenger} ${p.id === activePassengerId ? styles.passengerActive : ''}`}>
                  <button type="button" className={styles.passengerButton} onClick={() => setActivePassengerId(p.id)}>
                    <span className={styles.initials}>{initials(p)}</span>
                    <span className={styles.passengerName}>
                      <strong>
                        {p.firstName} {p.lastName}
                      </strong>
                      <span>{p.type === 'CHD' ? 'Child' : 'Adult'}{carriesInfant(p.id) ? ' with infant' : ''}</span>
                    </span>
                    <span className={styles.seatValue}>
                      <strong>{seat || 'No seat'}</strong>
                      {seat && !ticketed && <span>{price > 0 ? formatMoney(price, booking.currency) : 'Included'}</span>}
                    </span>
                  </button>
                  {seat && (!ticketed || paidSeatCharge(p.id) === 0) && (
                    <button type="button" className={styles.clear} onClick={() => clearSeat(p.id)}>
                      Remove
                    </button>
                  )}
                </div>
              )
            })}
          </div>

          {seatMap ? (
            <>
              <div className={styles.legend}>
                <SeatLegend seatMap={seatMap} currency={booking.currency} />
              </div>
              <SeatMap
                seatMap={seatMap}
                occupants={occupants}
                activeSeat={segmentDraft[activePassengerId]}
                blockedReasonFor={blockedReasonFor}
                currency={booking.currency}
                onSelect={selectSeat}
              />
              <p className={styles.aircraft}>
                {seatMap.aircraft} · {segment.flight.flightNumber}
              </p>
            </>
          ) : (
            !mapError && <PageLoader message="Loading seat map" />
          )}
        </Card>

        <div className={styles.actions}>
          {!ticketed ? (
            <Button variant="ghost" to={`/booking/${pnr}/payment`}>
              Skip seat selection
            </Button>
          ) : (
            <Button variant="secondary" to={`/trips/${pnr}`}>
              Cancel
            </Button>
          )}
          <Button size="lg" iconRight={ticketed ? undefined : ArrowRight} loading={saving} onClick={save} disabled={expired}>
            {ticketed ? 'Save seats' : 'Continue to payment'}
          </Button>
        </div>
      </SplitLayout>
    </>
  )
}
