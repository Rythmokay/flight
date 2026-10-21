import { useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { ArrowRight, Search } from 'lucide-react'
import { bookingApi } from '../api/bookingApi'
import BookingStepper from '../components/layout/BookingStepper'
import SplitLayout from '../components/layout/SplitLayout'
import ContactForm from '../components/booking/ContactForm'
import PassengerForm from '../components/booking/PassengerForm'
import SelectionSummary from '../components/booking/SelectionSummary'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import Checkbox from '../components/ui/Checkbox'
import EmptyState from '../components/ui/EmptyState'
import { useAuth } from '../context/AuthContext'
import { useBookingFlow } from '../context/BookingFlowContext'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import type { ContactDetails } from '../types/booking'
import type { Option, PassengerType } from '../types/common'
import type { FareSelection, FlightSearch } from '../types/flight'
import type { UserProfile } from '../types/user'
import { parseApiError } from '../utils/errors'
import {
  emptyPassenger,
  hasErrors,
  toPassengerPayload,
  validateContact,
  validatePassenger,
  type FormErrors,
  type PassengerFormValues,
  type TravelContext,
} from '../utils/passengerValidation'
import styles from './PassengerDetailsPage.module.css'

/** One empty form per passenger: adults first, then children, then infants. */
function buildPassengers(search: FlightSearch): PassengerFormValues[] {
  const counts: [PassengerType, number][] = [
    ['ADT', search.adults],
    ['CHD', search.children],
    ['INF', search.infants],
  ]
  const passengers: PassengerFormValues[] = []
  for (const [type, count] of counts) {
    for (let number = 1; number <= count; number++) {
      passengers.push(emptyPassenger(type, number))
    }
  }
  return passengers
}

/** Fills a passenger form with the signed-in member's own details. */
function fromProfile(user: UserProfile, passenger: PassengerFormValues): PassengerFormValues {
  return {
    ...passenger,
    title: user.title,
    firstName: user.firstName,
    lastName: user.lastName,
    dateOfBirth: user.dateOfBirth || '',
    gender: user.gender || '',
    nationality: user.nationality || 'IN',
    frequentFlyerNumber: user.loyaltyNumber,
  }
}

/** Dates and destinations of the chosen flights decide which passenger rules apply. */
function travelContextFor(flights: FareSelection[]): TravelContext {
  const first = flights[0].flight
  const last = flights[flights.length - 1].flight
  return {
    firstTravelDate: first.departureLocal.slice(0, 10),
    lastTravelDate: last.departureLocal.slice(0, 10),
    international: flights.some((selection) => selection.flight.international),
  }
}

/** Makes sure flights were chosen, then shows the passenger form. */
export default function PassengerDetailsPage() {
  useDocumentTitle('Passenger details')
  const { search, outbound, inbound } = useBookingFlow()

  const needsReturn = search?.tripType === 'ROUND_TRIP'
  if (!search || !outbound || (needsReturn && !inbound)) {
    return (
      <div className="container">
        <EmptyState
          icon={Search}
          title="Start by choosing your flights"
          description="Your flight selection has expired or is incomplete. Search again to continue."
          action={<Button to="/">Search flights</Button>}
        />
      </div>
    )
  }

  return <PassengerDetailsForm search={search} outbound={outbound} inbound={inbound} />
}

interface PassengerDetailsFormProps {
  search: FlightSearch
  outbound: FareSelection
  inbound: FareSelection | null
}

function PassengerDetailsForm({ search, outbound, inbound }: PassengerDetailsFormProps) {
  const navigate = useNavigate()
  const { user } = useAuth()

  const selections = inbound ? [outbound, inbound] : [outbound]
  const trip = travelContextFor(selections)

  // "I'm travelling" pre-fills the first adult with the member's details.
  const [travelling, setTravelling] = useState(true)
  const [passengers, setPassengers] = useState<PassengerFormValues[]>(() => {
    const list = buildPassengers(search)
    if (user) list[0] = fromProfile(user, list[0])
    return list
  })
  const [contact, setContact] = useState<ContactDetails>({
    email: user?.email || '',
    phoneCountryCode: user?.phoneCountryCode || '+91',
    phoneNumber: user?.phoneNumber || '',
  })
  const [passengerErrors, setPassengerErrors] = useState<FormErrors[]>([])
  const [contactErrors, setContactErrors] = useState<FormErrors>({})
  const [formError, setFormError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  // Adults an infant can sit with. The value is the adult's position in the passenger list.
  const adultOptions: Option[] = []
  passengers.forEach((passenger, index) => {
    if (passenger.type !== 'ADT') return
    const name = passenger.firstName ? `${passenger.firstName} ${passenger.lastName}` : `Adult ${passenger.typeIndex}`
    adultOptions.push({ value: String(index), label: name })
  })

  const updatePassenger = (index: number, changes: Partial<PassengerFormValues>) => {
    setPassengers((list) => list.map((passenger, i) => (i === index ? { ...passenger, ...changes } : passenger)))
  }

  const toggleTravelling = (checked: boolean) => {
    setTravelling(checked)
    const firstPassenger = checked && user ? fromProfile(user, passengers[0]) : emptyPassenger('ADT', 1)
    updatePassenger(0, firstPassenger)
  }

  const showFormError = (message: string) => {
    setFormError(message)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault()

    const newPassengerErrors = passengers.map((passenger) => validatePassenger(passenger, trip))
    const newContactErrors = validateContact(contact)
    setPassengerErrors(newPassengerErrors)
    setContactErrors(newContactErrors)
    if (newPassengerErrors.some(hasErrors) || hasErrors(newContactErrors)) {
      showFormError('Please review the highlighted details.')
      return
    }

    setSubmitting(true)
    setFormError(null)
    try {
      const booking = await bookingApi.create({
        tripType: search.tripType,
        fareIds: selections.map((selection) => selection.fare.fareId),
        passengers: passengers.map(toPassengerPayload),
        contact,
      })
      navigate(`/booking/${booking.pnr}/seats`)
    } catch (err) {
      showFormError(parseApiError(err).message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <>
      <BookingStepper current="Passengers" />
      <form onSubmit={onSubmit} noValidate>
        <SplitLayout aside={<SelectionSummary search={search} outbound={outbound} inbound={inbound} />}>
          <header>
            <h1 className={styles.title}>Who's travelling?</h1>
            <p className={styles.subtitle}>
              {trip.international
                ? 'This is an international journey. Passport details are required for every passenger.'
                : 'For domestic flights, carry a government-issued photo ID that matches the name entered below.'}
            </p>
          </header>

          {formError && <Alert tone="danger">{formError}</Alert>}

          {user && (
            <div className={styles.travellingToggle}>
              <Checkbox
                checked={travelling}
                onChange={(event) => toggleTravelling(event.target.checked)}
                label={`I'm travelling (${user.firstName} ${user.lastName}, Rythm Miles ${user.loyaltyNumber})`}
              />
            </div>
          )}

          {passengers.map((passenger, index) => (
            <PassengerForm
              key={`${passenger.type}-${passenger.typeIndex}`}
              index={index}
              passenger={passenger}
              errors={passengerErrors[index]}
              onChange={(changes) => updatePassenger(index, changes)}
              international={trip.international}
              adultOptions={adultOptions}
              travelDate={trip.firstTravelDate}
            />
          ))}

          <ContactForm
            contact={contact}
            errors={contactErrors}
            onChange={(changes) => setContact((current) => ({ ...current, ...changes }))}
          />

          <div className={styles.actions}>
            <Button variant="secondary" onClick={() => navigate(-1)}>
              Back to flights
            </Button>
            <Button type="submit" size="lg" loading={submitting} iconRight={ArrowRight}>
              Continue to seats
            </Button>
          </div>
        </SplitLayout>
      </form>
    </>
  )
}
