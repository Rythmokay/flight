import { useEffect } from 'react'
import { Clock } from 'lucide-react'
import { useCountdown } from '../../hooks/useCountdown'
import type { IsoInstant } from '../../types/common'
import styles from './HoldTimer.module.css'

/** Shows how long the seats remain held before the unpaid booking is released. */
interface HoldTimerProps {
  expiresAt: IsoInstant | null
  /** Called once when the countdown reaches zero. */
  onExpire?: () => void
}

export default function HoldTimer({ expiresAt, onExpire }: HoldTimerProps) {
  const remaining = useCountdown(expiresAt)

  useEffect(() => {
    if (remaining === 0) onExpire?.()
  }, [remaining, onExpire])

  if (remaining === null) return null

  const minutes = Math.floor(remaining / 60)
  const seconds = String(remaining % 60).padStart(2, '0')
  const urgent = remaining < 180

  return (
    <div className={`${styles.timer} ${urgent ? styles.urgent : ''}`} role="timer" aria-live="off">
      <Clock size={18} aria-hidden />
      {remaining > 0 ? (
        <span>
          Seats held for <strong className="tabular">{minutes}:{seconds}</strong>
        </span>
      ) : (
        <span>Your seat hold has expired</span>
      )}
    </div>
  )
}
