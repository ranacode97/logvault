import { useState, useEffect, useRef } from 'react'

/**
 * Polls an async function on a fixed interval.
 * Returns the latest data, a loading flag, and any error.
 *
 * Interview talking point:
 *   "I use a ref to track whether the component is still mounted
 *    so we don't setState on an unmounted component — a common
 *    React memory leak."
 */
export function usePolling<T>(
  fn: () => Promise<T>,
  intervalMs: number,
  deps: unknown[] = []
) {
  const [data, setData]       = useState<T | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError]     = useState<string | null>(null)
  const mounted = useRef(true)

  useEffect(() => {
    mounted.current = true

    const fetch = async () => {
      try {
        const result = await fn()
        if (mounted.current) {
          setData(result)
          setError(null)
          setLoading(false)
        }
      } catch (e) {
        if (mounted.current) {
          setError(e instanceof Error ? e.message : 'Unknown error')
          setLoading(false)
        }
      }
    }

    fetch()
    const id = setInterval(fetch, intervalMs)
    return () => {
      mounted.current = false
      clearInterval(id)
    }
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [intervalMs, ...deps])

  return { data, loading, error }
}
