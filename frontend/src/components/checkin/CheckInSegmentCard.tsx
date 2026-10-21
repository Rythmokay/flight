import type { CheckInSegment } from '../../types/checkin'
import type { FormErrors } from '../../utils/passengerValidation'
import { useState } from 'react'
import { Check } from 'lucide-react'
import { formatDate, formatDateTime } from '../../utils/format'
import FlightTimeline from '../flights/FlightTimeline'
import Alert from '../ui/Alert'
import Badge from '../ui/Badge'
import Button from '../ui/Button'
import Checkbox from '../ui/Checkbox'
import styles from './CheckInSegmentCard.module.css'

const RESTRICTED_ITEMS = [
  'Lithium batteries and power banks in checked baggage',
  'Flammable liquids, gases and aerosols',
  'Explosives, fireworks and ammunition',
  'Corrosives, toxic and radioactive materials',
]

interface CheckInSegmentCardProps {
  segment: CheckInSegment
  submitting: boolean
  onCheckIn: (segmentId: number, passengerIds: number[]) => void
  onViewPasses: () => void
}

/** One flight on the check-in page: passengers to check in plus the required declarations. */
export default function CheckInSegmentCard({ segment, submitting, onCheckIn, onViewPasses }: CheckInSegmentCardProps) {
  const pending = segment.passengers.filter((passenger) => !passenger.checkedIn)
  // Everyone not yet checked in starts selected.
  const [selected, setSelected] = useState<number[]>(() => pending.map((passenger) => passenger.passengerId))
  const [dangerousGoods, setDangerousGoods] = useState(false)
  const [documents, setDocuments] = useState(false)
  const [errors, setErrors] = useState<FormErrors>({})

  const toggle = (passengerId: number) => {
    setSelected((ids) => (ids.includes(passengerId) ? ids.filter((id) => id !== passengerId) : [...ids, passengerId]))
  }

  const submit = () => {
    const next: FormErrors = {}
    if (selected.length === 0) next.passengers = 'Select at least one passenger'
    if (!dangerousGoods) next.dangerousGoods = 'Please confirm the dangerous goods declaration'
    if (!documents) next.documents = 'Please confirm your travel documents'
    setErrors(next)
    if (Object.keys(next).length === 0) onCheckIn(segment.segmentId, selected)
  }

  const anyCheckedIn = segment.passengers.some((passenger) => passenger.checkedIn)

  return (
    <article className={styles.card}>
      <header className={styles.header}>
        <div>
          <h3>
            {segment.flight.origin.city} to {segment.flight.destination.city}
          </h3>
          <span>
            {formatDate(segment.flight.departureLocal)} · {segment.flight.flightNumber} · {segment.fareName}
          </span>
        </div>
        {segment.open ? <Badge tone="success">Check-in open</Badge> : <Badge tone="neutral">Check-in closed</Badge>}
      </header>

      <div className={styles.timeline}>
        <FlightTimeline flight={segment.flight} size="sm" />
      </div>

      {!segment.open && (
        <div className={styles.body}>
          <Alert tone="info">{segment.message}</Alert>
        </div>
      )}

      {segment.open && (
        <div className={styles.body}>
          <h4 className={styles.subheading}>Passengers</h4>
          <ul className={styles.passengers}>
            {segment.passengers.map((passenger) => (
              <li key={passenger.passengerId}>
                {passenger.checkedIn ? (
                  <span className={styles.done}>
                    <Check size={16} aria-hidden /> {passenger.name}
                  </span>
                ) : (
                  <label className={styles.passengerLabel}>
                    <input type="checkbox" checked={selected.includes(passenger.passengerId)} onChange={() => toggle(passenger.passengerId)} />
                    {passenger.name}
                  </label>
                )}
                <span className={styles.passengerMeta}>
                  {passenger.infantName && `with infant ${passenger.infantName} · `}
                  {passenger.seatNumber ? `Seat ${passenger.seatNumber}` : 'Seat assigned at check-in'}
                  {passenger.checkedIn && ' · Checked in'}
                </span>
              </li>
            ))}
          </ul>
          {errors.passengers && <p className={styles.error}>{errors.passengers}</p>}

          {pending.length > 0 && (
            <>
              <div className={styles.declaration}>
                <h4 className={styles.subheading}>Dangerous goods declaration</h4>
                <p>For safety reasons, the following must not be carried in your baggage:</p>
                <ul>
                  {RESTRICTED_ITEMS.map((item) => (
                    <li key={item}>{item}</li>
                  ))}
                </ul>
                <Checkbox
                  checked={dangerousGoods}
                  onChange={(event) => setDangerousGoods(event.target.checked)}
                  error={errors.dangerousGoods}
                  label="I confirm that I and the passengers I am checking in are not carrying any prohibited dangerous goods."
                />
                <Checkbox
                  checked={documents}
                  onChange={(event) => setDocuments(event.target.checked)}
                  error={errors.documents}
                  label="I confirm each passenger holds valid travel documents (photo ID, passport and visa where required) for this journey."
                />
              </div>
              <p className={styles.closes}>Online check-in closes {formatDateTime(segment.closesAt)}.</p>
            </>
          )}

          <div className={styles.actions}>
            {anyCheckedIn && (
              <Button variant="secondary" onClick={onViewPasses}>
                View boarding passes
              </Button>
            )}
            {pending.length > 0 && (
              <Button onClick={submit} loading={submitting}>
                Check in {selected.length > 0 ? `${selected.length} passenger${selected.length > 1 ? 's' : ''}` : ''}
              </Button>
            )}
          </div>
        </div>
      )}
    </article>
  )
}
