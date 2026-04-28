import { useState, useEffect, useRef } from 'react'

/**
 * Polls an async function on a fixed interval.
 *
 * Interview talking point:
 *   "The mounted ref prevents setState being called on an unmounted
 *    component — a common React memory leak when using setInterval."
 */
export function usePolling(fn, intervalMs, deps = []) {
  const [data, setData]       = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError]     = useState(null)
  const mounted = useRef(true)

  useEffect(() => {
    mounted.current = true

    const poll = async () => {
      try {
        const result = await fn()
        if (mounted.current) {
          setData(result)
          setError(null)
          setLoading(false)
        }
      } catch (e) {
        if (mounted.current) {
          setError(e.message)
          setLoading(false)
        }
      }
    }

    poll()
    const id = setInterval(poll, intervalMs)
    return () => {
      mounted.current = false
      clearInterval(id)
    }
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [intervalMs, ...deps])

  return { data, loading, error }
}
