import type { Severity, DashboardStats } from '../types'

interface Props {
  stats: DashboardStats | null
  activeFilter: Severity | null
  onFilter: (s: Severity | null) => void
}

const SEV_CONFIG: { key: Severity; label: string; color: string; bg: string }[] = [
  { key: 'INFO',     label: 'info',     color: '#378ADD', bg: 'rgba(55,138,221,0.12)' },
  { key: 'WARN',     label: 'warn',     color: '#EF9F27', bg: 'rgba(239,159,39,0.12)' },
  { key: 'ERROR',    label: 'error',    color: '#E24B4A', bg: 'rgba(226,75,74,0.12)'  },
  { key: 'CRITICAL', label: 'critical', color: '#F09595', bg: 'rgba(240,149,149,0.15)'},
]

function countFor(stats: DashboardStats | null, key: Severity): number {
  if (!stats) return 0
  return {
    INFO:     stats.countByInfo,
    WARN:     stats.countByWarn,
    ERROR:    stats.countByError,
    CRITICAL: stats.countByCritical,
  }[key]
}

export function SeverityBar({ stats, activeFilter, onFilter }: Props) {
  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
      {SEV_CONFIG.map(({ key, label, color, bg }) => {
        const active = activeFilter === key
        const dimmed = activeFilter !== null && !active
        return (
          <button
            key={key}
            onClick={() => onFilter(active ? null : key)}
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 6,
              padding: '4px 12px',
              borderRadius: 20,
              border: `0.5px solid ${color}44`,
              background: bg,
              color,
              fontSize: 12,
              fontWeight: 500,
              cursor: 'pointer',
              opacity: dimmed ? 0.3 : 1,
              transition: 'opacity 0.15s',
              fontFamily: 'inherit',
            }}
          >
            <span style={{
              width: 6, height: 6, borderRadius: '50%', background: color,
              animation: key === 'CRITICAL' ? 'blink 1s ease-in-out infinite' : 'none',
              flexShrink: 0,
            }} />
            {countFor(stats, key).toLocaleString()} {label}
          </button>
        )
      })}
    </div>
  )
}
