import { useEffect, useState } from 'react'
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
import type { Booking, BookingPassenger, SeatAssignment } from '../types/booking'
import type { Seat, SeatMap as SeatMapData } from '../types/seat'
import { parseApiError } from '../utils/errors'
import { formatMoney } from '../utils/format'
import styles from './SeatSelectionPage.module.css'

/**
 * The seats the customer has picked but not saved yet:
 * segment id -> passenger id -> seat number (null = no seat).
 */
type SeatDraft = Record<number, Record<number, string | null>>

/** Builds the starting draft from the seats already saved on the booking. */
function draftFromBooking(booking: Booking): SeatDraft {
  const draft: SeatDraft = {}
  for (const segment of booking.segments) {
    draft[segment.segmentId] = {}
    for (const passenger of booking.passengers) {
      if (passenger.type === 'INF') continue // infants sit on an adult's lap
      const coupon = passenger.coupons.find((coupon) => coupon.segmentId === segment.segmentId)
      draft[segment.segmentId][passenger.id] = coupon?.seatNumber ?? null
    }
  }
  return draft
}

/** Converts the draft into the list of seat changes the API expects. */
function draftToAssignments(draft: SeatDraft): SeatAssignment[] {
  const assignments: SeatAssignment[] = []
  for (const [segmentId, seats] of Object.entries(draft)) {
    for (const [passengerId, seatNumber] of Object.entries(seats)) {
      assignments.push({ segmentId: Number(segmentId), passengerId: Number(passengerId), seatNumber })
    }
  }
  return assignments
}

/** "Ananya Sharma" -> "AS" */
function initials(passenger: BookingPassenger): string {
  return `${passenger.firstName.charAt(0)}${passenger.lastName.charAt(0)}`.toUpperCase()
}

function allSeatsOf(seatMap: SeatMapData): Seat[] {
  return seatMap.rows.flatMap((row) => row.seats)
}

/** Loads the booking, then shows the seat picker. */
export default function SeatSelectionPage() {
  useDocumentTitle('Choose your seats')
  const { pnr = '' } = useParams()
  const { booking, error, loading, lastName } = useBooking(pnr)

  if (loading) return <PageLoader />

  if (error || !booking) {
    return (
      <div className="container">
        <EmptyState
          icon={Armchair}
          title="Booking not available"
          description={error?.message}
          action={<Button to="/manage-booking">Find a booking</Button>}
        />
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

  return <SeatPicker booking={booking} lastName={lastName} />
}

interface SeatPickerProps {
  booking: Booking
  lastName?: string
}

function SeatPicker({ booking, lastName }: SeatPickerProps) {
  const navigate = useNavigate()
  const pnr = booking.pnr
  // Once paid, customers may only move to seats their fare already covers.
  const ticketed = booking.status === 'CONFIRMED'
  const seatedPassengers = booking.passengers.filter((passenger) => passenger.type !== 'INF')

  const [segmentId, setSegmentId] = useState(booking.segments[0].segmentId)
  const [activePassengerId, setActivePassengerId] = useState(seatedPassengers[0]?.id ?? 0)
  const [draft, setDraft] = useState<SeatDraft>(() => draftFromBooking(booking))
  const [seatMaps, setSeatMaps] = useState<Record<number, SeatMapData>>({})
  const [mapError, setMapError] = useState<string | null>(null)
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState<string | null>(null)
  const [expired, setExpired] = useState(false)

  // Load each flight's seat map the first time its tab is opened.
  useEffect(() => {
    if (seatMaps[segmentId]) return
    bookingApi
      .seatMap(pnr, segmentId, lastName)
      .then((seatMap) => setSeatMaps((maps) => ({ ...maps, [segmentId]: seatMap })))
      .catch((err: unknown) => setMapError(parseApiError(err).message))
  }, [pnr, segmentId, lastName, seatMaps])

  const seatMap = seatMaps[segmentId]
  const segment = booking.segments.find((segment) => segment.segmentId === segmentId) ?? booking.segments[0]
  const segmentDraft = draft[segmentId]
  const activePassenger = seatedPassengers.find((candidate) => candidate.id === activePassengerId)

  // Seat number -> initials, for seats taken by passengers in this booking.
  const occupants: Record<string, string> = {}
  for (const passenger of seatedPassengers) {
    const seatNumber = segmentDraft[passenger.id]
    if (seatNumber) occupants[seatNumber] = initials(passenger)
  }

  const carriesInfant = (passengerId: number) =>
    booking.passengers.some((passenger) => passenger.accompanyingAdultId === passengerId)

  /** What the passenger already paid for their seat on this flight (relevant after ticketing). */
  const paidSeatCharge = (passengerId: number) => {
    const passenger = booking.passengers.find((candidate) => candidate.id === passengerId)
    const coupon = passenger?.coupons.find((coupon) => coupon.segmentId === segmentId)
    return coupon?.seatCharge ?? 0
  }

  /** Returns why the active passenger can't take this seat, or null if they can. */
  const blockedReasonFor = (seat: Seat): string | null => {
    if (!activePassenger) return 'Select a passenger first'
    const exitRowNotAllowed =
      activePassenger.type !== 'ADT' || carriesInfant(activePassenger.id) || activePassenger.specialAssistance !== 'NONE'
    if (seat.exitRow && exitRowNotAllowed) {
      return 'Exit row seats are for adults without an infant who can assist in an emergency'
    }
    if (ticketed && seat.price > paidSeatCharge(activePassenger.id)) {
      return 'Chargeable seats can only be purchased before payment'
    }
    return null
  }

  const selectSeat = (seat: Seat) => {
    if (occupants[seat.seatNumber]) return
    const updatedSegment = { ...segmentDraft, [activePassengerId]: seat.seatNumber }
    setDraft({ ...draft, [segmentId]: updatedSegment })

    // Move on to the next passenger who still needs a seat.
    const nextPassenger = seatedPassengers.find((passenger) => !updatedSegment[passenger.id])
    if (nextPassenger) setActivePassengerId(nextPassenger.id)
  }

  const clearSeat = (passengerId: number) => {
    setDraft({ ...draft, [segmentId]: { ...segmentDraft, [passengerId]: null } })
  }

  /** Seat charges for the current draft (only charged before payment). */
  const draftSeatCharges = (): number => {
    if (ticketed) return 0
    let total = 0
    for (const [id, seats] of Object.entries(draft)) {
      const map = seatMaps[Number(id)]
      if (!map) {
        // Seat map not loaded yet: use the charges already saved on the booking.
        for (const passenger of booking.passengers) {
          total += passenger.coupons.find((coupon) => coupon.segmentId === Number(id))?.seatCharge ?? 0
        }
        continue
      }
      const seatsOnFlight = allSeatsOf(map)
      for (const seatNumber of Object.values(seats)) {
        total += seatsOnFlight.find((seat) => seat.seatNumber === seatNumber)?.price ?? 0
      }
    }
    return total
  }

  const seatCharges = draftSeatCharges()
  const summary: Booking = {
    ...booking,
    seatChargeTotal: seatCharges,
    totalAmount: booking.baseFareTotal + booking.taxTotal + seatCharges,
  }

  const save = async () => {
    setSaving(true)
    setSaveError(null)
    try {
      await bookingApi.assignSeats(pnr, draftToAssignments(draft), lastName)
      navigate(ticketed ? `/trips/${pnr}` : `/booking/${pnr}/payment`)
    } catch (err) {
      setSaveError(parseApiError(err).message)
      setSeatMaps({}) // reload seat maps in case someone else took a seat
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
            <BookingSummary booking={summary} />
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

        {expired && (
          <Alert tone="danger" title="Your seat hold has expired">
            Please start a new search to book these flights.
          </Alert>
        )}
        {saveError && <Alert tone="danger">{saveError}</Alert>}
        {mapError && <Alert tone="danger">{mapError}</Alert>}

        {booking.segments.length > 1 && (
          <div className={styles.segmentTabs} role="tablist">
            {booking.segments.map((segment) => (
              <button
                key={segment.segmentId}
                type="button"
                role="tab"
                aria-selected={segment.segmentId === segmentId}
                className={`${styles.segmentTab} ${segment.segmentId === segmentId ? styles.segmentTabActive : ''}`}
                onClick={() => setSegmentId(segment.segmentId)}
              >
                <strong>
                  {segment.flight.origin.iataCode} → {segment.flight.destination.iataCode}
                </strong>
                <span>
                  {segment.flight.flightNumber} · {segment.fareName}
                </span>
              </button>
            ))}
          </div>
        )}

        <Card padded={false}>
          <div className={styles.passengers}>
            {seatedPassengers.map((passenger) => {
              const seatNumber = segmentDraft[passenger.id]
              const seat = seatMap && seatNumber ? allSeatsOf(seatMap).find((segment) => segment.seatNumber === seatNumber) : undefined
              const price = seat?.price ?? 0
              const isActive = passenger.id === activePassengerId
              const canRemove = seatNumber && (!ticketed || paidSeatCharge(passenger.id) === 0)

              return (
                <div key={passenger.id} className={`${styles.passenger} ${isActive ? styles.passengerActive : ''}`}>
                  <button type="button" className={styles.passengerButton} onClick={() => setActivePassengerId(passenger.id)}>
                    <span className={styles.initials}>{initials(passenger)}</span>
                    <span className={styles.passengerName}>
                      <strong>
                        {passenger.firstName} {passenger.lastName}
                      </strong>
                      <span>
                        {passenger.type === 'CHD' ? 'Child' : 'Adult'}
                        {carriesInfant(passenger.id) ? ' with infant' : ''}
                      </span>
                    </span>
                    <span className={styles.seatValue}>
                      <strong>{seatNumber || 'No seat'}</strong>
                      {seatNumber && !ticketed && (
                        <span>{price > 0 ? formatMoney(price, booking.currency) : 'Included'}</span>
                      )}
                    </span>
                  </button>
                  {canRemove && (
                    <button type="button" className={styles.clear} onClick={() => clearSeat(passenger.id)}>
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
                activeSeat={segmentDraft[activePassengerId] ?? null}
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
          {ticketed ? (
            <Button variant="secondary" to={`/trips/${pnr}`}>
              Cancel
            </Button>
          ) : (
            <Button variant="ghost" to={`/booking/${pnr}/payment`}>
              Skip seat selection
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
