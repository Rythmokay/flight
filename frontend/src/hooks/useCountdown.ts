import { useEffect, useState } from 'react'
import type { IsoInstant } from '../types/common'

function secondsUntil(target: IsoInstant | null): number | null {
  if (!target) return null
  const millisecondsLeft = new Date(target).getTime() - Date.now()
  return Math.max(0, Math.floor(millisecondsLeft / 1000))
}

/** Seconds left until `target`, updated every second. Null when there is no target. */
export function useCountdown(target: IsoInstant | null): number | null {
  const [remaining, setRemaining] = useState(() => secondsUntil(target))

  useEffect(() => {
    setRemaining(secondsUntil(target))
    if (!target) return undefined

    const timer = setInterval(() => setRemaining(secondsUntil(target)), 1000)
    return () => clearInterval(timer)
  }, [target])

  return remaining
}
