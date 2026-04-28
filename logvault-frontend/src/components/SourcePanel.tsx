import type { LogSource } from '../types'

interface Props {
  sources: LogSource[]
  selectedId: number | null
  onSelect: (id: number | null) => void
}

export function SourcePanel({ sources, selectedId, onSelect }: Props) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
      {sources.map(src => {
        const selected = selectedId === src.id
        const barColor =
          src.healthPercent >= 90 ? '#1D9E75' :
          src.healthPercent >= 70 ? '#EF9F27' : '#E24B4A'

        return (
          <div
            key={src.id}
            onClick={() => onSelect(selected ? null : src.id)}
            style={{
              padding: '9px 11px',
              borderRadius: 8,
              border: selected ? '0.5px solid #378ADD66' : '0.5px solid #1e2130',
              background: selected ? 'rgba(55,138,221,0.08)' : 'transparent',
              cursor: 'pointer',
              transition: 'background 0.12s, border-color 0.12s',
            }}
          >
            <div style={{ fontSize: 13, fontWeight: 500, color: '#c4c8d4' }}>
              {src.name}
            </div>
            <div style={{ fontSize: 11, color: '#4a5168', marginTop: 2 }}>
              {src.totalEntries.toLocaleString()} entries · {src.healthPercent}%
            </div>
            <div style={{
              height: 3, borderRadius: 2, background: '#1e2130',
              marginTop: 7, overflow: 'hidden',
            }}>
              <div style={{
                height: '100%', borderRadius: 2,
                width: `${src.healthPercent}%`,
                background: barColor,
                transition: 'width 0.6s',
              }} />
            </div>
          </div>
        )
      })}
    </div>
  )
}
