import { useEffect, useState } from 'react'

/** Seconds remaining until the given ISO instant; null when no target is set. */
export function useCountdown(targetIso) {
  const compute = () => (targetIso ? Math.max(0, Math.floor((new Date(targetIso) - Date.now()) / 1000)) : null)
  const [remaining, setRemaining] = useState(compute)

  useEffect(() => {
    setRemaining(compute())
    if (!targetIso) return undefined
    const id = setInterval(() => setRemaining(compute()), 1000)
    return () => clearInterval(id)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [targetIso])

  return remaining
}
