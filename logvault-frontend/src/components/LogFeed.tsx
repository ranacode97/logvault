import { useState, useRef, useEffect } from 'react'
import type { LogEntry, Severity } from '../types'

interface Props {
  entries: LogEntry[]
  loading: boolean
}

const SEV_STYLE: Record<Severity, { color: string; bg: string }> = {
  INFO:     { color: '#378ADD', bg: 'rgba(55,138,221,0.1)'  },
  WARN:     { color: '#EF9F27', bg: 'rgba(239,159,39,0.1)'  },
  ERROR:    { color: '#E24B4A', bg: 'rgba(226,75,74,0.1)'   },
  CRITICAL: { color: '#F09595', bg: 'rgba(240,149,149,0.15)'},
}

function msgColor(sev: Severity): string {
  if (sev === 'CRITICAL') return '#F09595'
  if (sev === 'ERROR')    return '#E24B4A'
  return '#b8bcc8'
}

function formatTime(iso: string): string {
  return new Date(iso).toTimeString().slice(0, 8)
}

export function LogFeed({ entries, loading }: Props) {
  const [search, setSearch]   = useState('')
  const [paused, setPaused]   = useState(false)
  const feedRef = useRef<HTMLDivElement>(null)
  const prevCount = useRef(0)

  // Auto-scroll to top when new entries arrive (unless paused)
  useEffect(() => {
    if (!paused && feedRef.current && entries.length !== prevCount.current) {
      feedRef.current.scrollTop = 0
      prevCount.current = entries.length
    }
  }, [entries, paused])

  const filtered = entries.filter(e =>
    !search || e.message.toLowerCase().includes(search.toLowerCase())
  )

  return (
    <div style={{ display: 'flex', flexDirection: 'column', flex: 1, minHeight: 0 }}>
      {/* Toolbar */}
      <div style={{
        padding: '7px 12px',
        borderBottom: '0.5px solid #1e2130',
        display: 'flex',
        alignItems: 'center',
        gap: 8,
      }}>
        <input
          value={search}
          onChange={e => setSearch(e.target.value)}
          placeholder="filter messages..."
          style={{
            background: '#161925',
            border: '0.5px solid #1e2130',
            borderRadius: 6,
            padding: '5px 10px',
            fontSize: 12,
            color: '#c4c8d4',
            fontFamily: "'JetBrains Mono', monospace",
            width: 200,
            outline: 'none',
          }}
        />
        <span style={{ fontSize: 12, color: '#4a5168', marginLeft: 'auto' }}>
          {filtered.length.toLocaleString()} entries
        </span>
        <button
          onClick={() => setPaused(p => !p)}
          style={{
            background: '#161925',
            border: '0.5px solid #1e2130',
            borderRadius: 6,
            padding: '5px 12px',
            fontSize: 12,
            color: paused ? '#1D9E75' : '#c4c8d4',
            cursor: 'pointer',
            fontFamily: 'inherit',
          }}
        >
          {paused ? '▶ resume' : '⏸ pause'}
        </button>
      </div>

      {/* Feed */}
      <div
        ref={feedRef}
        style={{
          flex: 1,
          overflowY: 'auto',
          padding: '4px 0',
          fontFamily: "'JetBrains Mono', monospace",
        }}
      >
        {loading && (
          <div style={{ padding: '16px 12px', fontSize: 12, color: '#4a5168' }}>
            Connecting to backend...
          </div>
        )}
        {filtered.map((entry, i) => {
          const sty = SEV_STYLE[entry.severity]
          return (
            <div
              key={entry.id ?? i}
              style={{
                display: 'grid',
                gridTemplateColumns: '64px 68px 90px 1fr',
                gap: 8,
                padding: '3px 12px',
                fontSize: 11.5,
                lineHeight: 1.55,
                transition: 'background 0.1s',
                alignItems: 'baseline',
              }}
              onMouseEnter={e => (e.currentTarget.style.background = '#161925')}
              onMouseLeave={e => (e.currentTarget.style.background = 'transparent')}
            >
              <span style={{ color: '#4a5168', whiteSpace: 'nowrap' }}>
                {formatTime(entry.timestamp)}
              </span>
              <span style={{
                fontSize: 10, fontWeight: 500, padding: '1px 5px',
                borderRadius: 3, textAlign: 'center',
                background: sty.bg, color: sty.color,
                fontFamily: "'DM Sans', sans-serif",
                animation: entry.severity === 'CRITICAL' ? 'blink 1s ease-in-out infinite' : 'none',
              }}>
                {entry.severity}
              </span>
              <span style={{ color: '#4a5168', fontSize: 11, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {entry.source}
              </span>
              <span style={{ color: msgColor(entry.severity), overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {entry.message}
              </span>
            </div>
          )
        })}
      </div>
    </div>
  )
}
