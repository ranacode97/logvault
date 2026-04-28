import { useEffect, useState } from 'react'
import type { Alert } from '../types'

interface Props {
  alerts: Alert[]
}

/**
 * Shows the most recent unacknowledged alert as a banner.
 * Auto-dismisses after 5 seconds.
 */
export function AlertBanner({ alerts }: Props) {
  const [visible, setVisible] = useState(false)
  const [current, setCurrent] = useState<Alert | null>(null)
  const lastId = alerts[0]?.id

  useEffect(() => {
    if (!alerts[0] || alerts[0].acknowledged) return
    setCurrent(alerts[0])
    setVisible(true)
    const t = setTimeout(() => setVisible(false), 5000)
    return () => clearTimeout(t)
  }, [lastId]) // eslint-disable-line react-hooks/exhaustive-deps

  if (!visible || !current) return null

  const isCrit = current.severity === 'CRITICAL'

  return (
    <div style={{
      padding: '7px 12px',
      borderTop: `0.5px solid ${isCrit ? '#791F1F' : '#633806'}`,
      background: isCrit ? 'rgba(121,31,31,0.2)' : 'rgba(99,56,6,0.2)',
      fontSize: 11.5,
      color: isCrit ? '#F09595' : '#EF9F27',
      fontFamily: "'JetBrains Mono', monospace",
      display: 'flex',
      alignItems: 'center',
      gap: 10,
      overflow: 'hidden',
    }}>
      <span style={{ flexShrink: 0, fontWeight: 500 }}>[ALERT]</span>
      <span style={{ color: '#4a5168', flexShrink: 0 }}>
        {new Date(current.firedAt).toTimeString().slice(0, 8)}
      </span>
      <span style={{ fontWeight: 500, flexShrink: 0 }}>{current.source}:</span>
      <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
        {current.message}
      </span>
      <button
        onClick={() => setVisible(false)}
        style={{
          marginLeft: 'auto', flexShrink: 0,
          background: 'transparent', border: 'none',
          color: '#4a5168', cursor: 'pointer', fontSize: 14,
          fontFamily: 'inherit',
        }}
      >
        ×
      </button>
    </div>
  )
}
