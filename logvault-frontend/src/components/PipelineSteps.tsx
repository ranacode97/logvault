interface Props {
  totalEntries: number
  totalAlerts: number
}

const STAGES = [
  { label: 'Parse',    desc: 'Strip timestamps & noise' },
  { label: 'Classify', desc: 'Assign severity level'    },
  { label: 'Alert',    desc: 'Fire if ERROR / CRITICAL' },
]

export function PipelineSteps({ totalEntries, totalAlerts }: Props) {
  const counts = [totalEntries, totalEntries, totalAlerts]

  return (
    <div style={{ display: 'flex', flexDirection: 'column' }}>
      {STAGES.map((stage, i) => (
        <div
          key={stage.label}
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: 10,
            padding: '7px 0',
            borderBottom: i < STAGES.length - 1 ? '0.5px solid #1e2130' : 'none',
          }}
        >
          <div style={{
            width: 20, height: 20, borderRadius: '50%', flexShrink: 0,
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            fontSize: 10, fontWeight: 500,
            background: 'rgba(29,158,117,0.15)',
            border: '0.5px solid rgba(29,158,117,0.4)',
            color: '#1D9E75',
          }}>
            {i + 1}
          </div>
          <div style={{ flex: 1, minWidth: 0 }}>
            <div style={{ fontSize: 12, fontWeight: 500, color: '#c4c8d4' }}>
              {stage.label}
            </div>
            <div style={{ fontSize: 11, color: '#4a5168', marginTop: 1 }}>
              {stage.desc}
            </div>
          </div>
          <div style={{ fontSize: 11, color: '#4a5168', flexShrink: 0 }}>
            {counts[i].toLocaleString()}
          </div>
        </div>
      ))}
    </div>
  )
}
