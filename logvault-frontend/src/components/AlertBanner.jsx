import { useState, useEffect } from 'react'

export function AlertBanner({ alerts }) {
  const [visible, setVisible] = useState(false)
  const [current, setCurrent] = useState(null)
  const latestId = alerts[0]?.id

  useEffect(() => {
    if (!alerts[0] || alerts[0].acknowledged) return
    setCurrent(alerts[0])
    setVisible(true)
    const t = setTimeout(() => setVisible(false), 5000)
    return () => clearTimeout(t)
  }, [latestId]) // re-run only when a new alert arrives

  if (!visible || !current) return null

  const isCrit = current.severity === 'CRITICAL'

  return (
    <div style={{
      padding: '7px 12px',
      borderTop: `0.5px solid ${isCrit ? '#791F1F' : '#633806'}`,
      background: isCrit ? 'rgba(121,31,31,0.2)' : 'rgba(99,56,6,0.2)',
      fontSize: 11.5, color: isCrit ? '#F09595' : '#EF9F27',
      fontFamily: "'JetBrains Mono', monospace",
      display: 'flex', alignItems: 'center', gap: 10,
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
        }}
      >
        ×
      </button>
    </div>
  )
}
