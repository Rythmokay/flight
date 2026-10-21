import { useEffect, useRef, useState } from 'react'
import { Minus, Plus, Users } from 'lucide-react'
import { CABINS, PASSENGER_TYPES } from '../../utils/constants'
import Button from '../ui/Button'
import styles from './PassengerPicker.module.css'

const MAX_SEATED = 9

function Counter({ type, value, min, max, onChange }) {
  const meta = PASSENGER_TYPES[type]
  return (
    <div className={styles.counterRow}>
      <div>
        <div className={styles.counterLabel}>{meta.label}</div>
        <div className={styles.counterHint}>{meta.hint}</div>
      </div>
      <div className={styles.counter}>
        <button type="button" onClick={() => onChange(value - 1)} disabled={value <= min} aria-label={`Fewer ${meta.label}`}>
          <Minus size={16} />
        </button>
        <span className="tabular" aria-live="polite">
          {value}
        </span>
        <button type="button" onClick={() => onChange(value + 1)} disabled={value >= max} aria-label={`More ${meta.label}`}>
          <Plus size={16} />
        </button>
      </div>
    </div>
  )
}

export default function PassengerPicker({ adults, children, infants, cabin, onChange }) {
  const [open, setOpen] = useState(false)
  const ref = useRef(null)

  useEffect(() => {
    const onClick = (e) => ref.current && !ref.current.contains(e.target) && setOpen(false)
    document.addEventListener('mousedown', onClick)
    return () => document.removeEventListener('mousedown', onClick)
  }, [])

  const seated = adults + children
  const total = seated + infants
  const cabinLabel = CABINS.find((c) => c.value === cabin)?.label

  const update = (patch) => {
    const next = { adults, children, infants, cabin, ...patch }
    next.infants = Math.min(next.infants, next.adults)
    onChange(next)
  }

  return (
    <div className={styles.picker} ref={ref}>
      <span className={styles.label}>Passengers and cabin</span>
      <button type="button" className={styles.trigger} onClick={() => setOpen((o) => !o)} aria-expanded={open}>
        <Users size={18} className={styles.icon} aria-hidden />
        <span className={styles.summary}>
          <strong>
            {total} {total === 1 ? 'Passenger' : 'Passengers'}
          </strong>
          <span>{cabinLabel}</span>
        </span>
      </button>
      {open && (
        <div className={styles.panel}>
          <Counter type="ADT" value={adults} min={1} max={MAX_SEATED - children} onChange={(v) => update({ adults: v })} />
          <Counter type="CHD" value={children} min={0} max={MAX_SEATED - adults} onChange={(v) => update({ children: v })} />
          <Counter type="INF" value={infants} min={0} max={adults} onChange={(v) => update({ infants: v })} />
          <p className={styles.note}>Up to 9 passengers per booking. One infant per adult.</p>

          <div className={styles.cabins} role="radiogroup" aria-label="Cabin">
            {CABINS.map((c) => (
              <button
                key={c.value}
                type="button"
                role="radio"
                aria-checked={cabin === c.value}
                className={`${styles.cabin} ${cabin === c.value ? styles.cabinActive : ''}`}
                onClick={() => update({ cabin: c.value })}
              >
                {c.label}
              </button>
            ))}
          </div>
          <Button variant="primary" fullWidth onClick={() => setOpen(false)}>
            Done
          </Button>
        </div>
      )}
    </div>
  )
}
