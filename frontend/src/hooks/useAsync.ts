import { useCallback, useEffect, useState, type DependencyList } from 'react'
import { parseApiError, type ParsedError } from '../utils/errors'

export interface AsyncState<T> {
  data: T | null
  error: ParsedError | null
  loading: boolean
  /** Runs the loader again. */
  reload: () => void
  /** Replaces the loaded data, e.g. after the user saves a change. */
  setData: (data: T) => void
}

/**
 * Loads data when the component mounts, and again whenever `deps` change.
 *
 *   const { data, loading, error } = useAsync(() => bookingApi.mine(), [])
 */
export function useAsync<T>(loader: () => Promise<T>, deps: DependencyList): AsyncState<T> {
  const [data, setData] = useState<T | null>(null)
  const [error, setError] = useState<ParsedError | null>(null)
  const [loading, setLoading] = useState(true)
  const [reloadCount, setReloadCount] = useState(0)

  // The caller decides when to reload through `deps`, like useEffect.
  // eslint-disable-next-line react-hooks/exhaustive-deps
  const load = useCallback(loader, deps)

  useEffect(() => {
    // Ignore the answer if the component unmounted or deps changed while we were waiting.
    let ignore = false
    setLoading(true)
    setError(null)

    load()
      .then((result) => {
        if (!ignore) setData(result)
      })
      .catch((err: unknown) => {
        if (!ignore) {
          setData(null)
          setError(parseApiError(err))
        }
      })
      .finally(() => {
        if (!ignore) setLoading(false)
      })

    return () => {
      ignore = true
    }
  }, [load, reloadCount])

  const reload = useCallback(() => setReloadCount((count) => count + 1), [])

  return { data, error, loading, reload, setData }
}
