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

export default function CheckInSegmentCard({ segment, submitting, onCheckIn, onViewPasses }) {
  const pending = segment.passengers.filter((p) => !p.checkedIn)
  const [selected, setSelected] = useState(() => pending.map((p) => p.passengerId))
  const [dangerousGoods, setDangerousGoods] = useState(false)
  const [documents, setDocuments] = useState(false)
  const [errors, setErrors] = useState({})

  const toggle = (id) => setSelected((ids) => (ids.includes(id) ? ids.filter((x) => x !== id) : [...ids, id]))

  const submit = () => {
    const next = {}
    if (selected.length === 0) next.passengers = 'Select at least one passenger'
    if (!dangerousGoods) next.dangerousGoods = 'Please confirm the dangerous goods declaration'
    if (!documents) next.documents = 'Please confirm your travel documents'
    setErrors(next)
    if (Object.keys(next).length === 0) onCheckIn(segment.segmentId, selected)
  }

  const anyCheckedIn = segment.passengers.some((p) => p.checkedIn)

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
            {segment.passengers.map((p) => (
              <li key={p.passengerId}>
                {p.checkedIn ? (
                  <span className={styles.done}>
                    <Check size={16} aria-hidden /> {p.name}
                  </span>
                ) : (
                  <label className={styles.passengerLabel}>
                    <input type="checkbox" checked={selected.includes(p.passengerId)} onChange={() => toggle(p.passengerId)} />
                    {p.name}
                  </label>
                )}
                <span className={styles.passengerMeta}>
                  {p.infantName && `with infant ${p.infantName} · `}
                  {p.seatNumber ? `Seat ${p.seatNumber}` : 'Seat assigned at check-in'}
                  {p.checkedIn && ' · Checked in'}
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
                  onChange={(e) => setDangerousGoods(e.target.checked)}
                  error={errors.dangerousGoods}
                  label="I confirm that I and the passengers I am checking in are not carrying any prohibited dangerous goods."
                />
                <Checkbox
                  checked={documents}
                  onChange={(e) => setDocuments(e.target.checked)}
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
