import { useMemo, useState } from 'react'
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
import { parseApiError } from '../utils/errors'
import { emptyPassenger, toPassengerPayload, validateContact, validatePassenger } from '../utils/passengerValidation'
import styles from './PassengerDetailsPage.module.css'

function buildPassengers(search) {
  const list = []
  ;[
    ['ADT', search.adults],
    ['CHD', search.children],
    ['INF', search.infants],
  ].forEach(([type, count]) => {
    for (let i = 1; i <= count; i++) list.push({ ...emptyPassenger(type), typeIndex: i })
  })
  return list
}

function fromProfile(user, passenger) {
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

export default function PassengerDetailsPage() {
  useDocumentTitle('Passenger details')
  const navigate = useNavigate()
  const { user } = useAuth()
  const { search, outbound, inbound } = useBookingFlow()

  const [travelling, setTravelling] = useState(true)
  const [passengers, setPassengers] = useState(() => {
    if (!search) return []
    const list = buildPassengers(search)
    if (user) list[0] = fromProfile(user, list[0])
    return list
  })
  const [contact, setContact] = useState({
    email: user?.email || '',
    phoneCountryCode: user?.phoneCountryCode || '+91',
    phoneNumber: user?.phoneNumber || '',
  })
  const [errors, setErrors] = useState({ passengers: [], contact: {} })
  const [formError, setFormError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  const ready = search && outbound && (search.tripType === 'ONE_WAY' || inbound)
  const travelContext = useMemo(() => {
    if (!ready) return null
    const flights = [outbound.flight, inbound?.flight].filter(Boolean)
    return {
      firstTravelDate: flights[0].departureLocal.slice(0, 10),
      lastTravelDate: flights[flights.length - 1].departureLocal.slice(0, 10),
      international: flights.some((f) => f.international),
    }
  }, [ready, outbound, inbound])

  if (!ready) {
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

  const adultOptions = passengers
    .map((p, index) => ({ p, index }))
    .filter(({ p }) => p.type === 'ADT')
    .map(({ p, index }) => ({
      value: String(index),
      label: p.firstName ? `${p.firstName} ${p.lastName}` : `Adult ${p.typeIndex}`,
    }))

  const updatePassenger = (index, patch) => {
    setPassengers((list) => list.map((p, i) => (i === index ? { ...p, ...patch } : p)))
  }

  const toggleTravelling = (checked) => {
    setTravelling(checked)
    updatePassenger(0, checked && user ? fromProfile(user, passengers[0]) : { ...emptyPassenger('ADT'), typeIndex: 1 })
  }

  const onSubmit = async (e) => {
    e.preventDefault()
    const passengerErrors = passengers.map((p) => validatePassenger(p, travelContext))
    const contactErrors = validateContact(contact)
    setErrors({ passengers: passengerErrors, contact: contactErrors })
    if (passengerErrors.some((pe) => Object.keys(pe).length) || Object.keys(contactErrors).length) {
      setFormError('Please review the highlighted details.')
      window.scrollTo({ top: 0, behavior: 'smooth' })
      return
    }

    setSubmitting(true)
    setFormError(null)
    try {
      const booking = await bookingApi.create({
        tripType: search.tripType,
        fareIds: [outbound.fare.fareId, inbound?.fare.fareId].filter(Boolean),
        passengers: passengers.map(toPassengerPayload),
        contact,
      })
      navigate(`/booking/${booking.pnr}/seats`)
    } catch (err) {
      setFormError(parseApiError(err).message)
      window.scrollTo({ top: 0, behavior: 'smooth' })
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
              {travelContext.international
                ? 'This is an international journey. Passport details are required for every passenger.'
                : 'For domestic flights, carry a government-issued photo ID that matches the name entered below.'}
            </p>
          </header>

          {formError && <Alert tone="danger">{formError}</Alert>}

          {user && (
            <div className={styles.travellingToggle}>
              <Checkbox
                checked={travelling}
                onChange={(e) => toggleTravelling(e.target.checked)}
                label={`I'm travelling (${user.firstName} ${user.lastName}, Altair Miles ${user.loyaltyNumber})`}
              />
            </div>
          )}

          {passengers.map((p, index) => (
            <PassengerForm
              key={`${p.type}-${p.typeIndex}`}
              index={index}
              passenger={p}
              errors={errors.passengers[index]}
              onChange={(patch) => updatePassenger(index, patch)}
              international={travelContext.international}
              adultOptions={adultOptions}
              travelDate={travelContext.firstTravelDate}
            />
          ))}

          <ContactForm contact={contact} errors={errors.contact} onChange={(patch) => setContact((c) => ({ ...c, ...patch }))} />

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
