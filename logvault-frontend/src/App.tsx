import { useState } from 'react'
import { api } from './api/client'
import { usePolling } from './hooks/usePolling'
import { SeverityBar } from './components/SeverityBar'
import { SourcePanel } from './components/SourcePanel'
import { PipelineSteps } from './components/PipelineSteps'
import { LogFeed } from './components/LogFeed'
import { AlertBanner } from './components/AlertBanner'
import type { Severity } from './types'

export default function App() {
  const [selectedSourceId, setSelectedSourceId] = useState<number | null>(null)
  const [severityFilter, setSeverityFilter]     = useState<Severity | null>(null)

  // Poll dashboard stats every 3 seconds
  const { data: stats } = usePolling(() => api.getDashboard(), 3000)

  // Poll log entries every 2 seconds, re-fetch when filters change
  const { data: entries, loading: entriesLoading } = usePolling(
    () => api.getEntries({
      sourceId: selectedSourceId ?? undefined,
      severity: severityFilter ?? undefined,
      limit: 100,
    }),
    2000,
    [selectedSourceId, severityFilter]
  )

  // Poll alerts every 4 seconds
  const { data: alerts } = usePolling(() => api.getAlerts(), 4000)

  const sources = stats?.sources ?? []
  const totalAlerts = (alerts ?? []).filter(a => !a.acknowledged).length

  return (
    <div style={{
      display: 'flex',
      flexDirection: 'column',
      height: '100vh',
      background: '#0d0f14',
      fontFamily: "'DM Sans', sans-serif",
      color: '#c4c8d4',
    }}>
      {/* Top bar */}
      <div style={{
        background: '#10131a',
        borderBottom: '0.5px solid #1e2130',
        padding: '10px 16px',
        display: 'flex',
        alignItems: 'center',
        gap: 12,
        flexWrap: 'wrap',
        flexShrink: 0,
      }}>
        <span style={{ fontSize: 15, fontWeight: 500, marginRight: 8, letterSpacing: '-0.3px' }}>
          Log<span style={{ color: '#378ADD' }}>Vault</span>
        </span>

        <SeverityBar
          stats={stats}
          activeFilter={severityFilter}
          onFilter={setSeverityFilter}
        />

        {/* Live indicator */}
        <div style={{ marginLeft: 'auto', display: 'flex', alignItems: 'center', gap: 6, fontSize: 12, color: '#4a5168' }}>
          <span style={{
            width: 7, height: 7, borderRadius: '50%',
            background: '#1D9E75',
            animation: 'blink 1.5s ease-in-out infinite',
            display: 'inline-block',
          }} />
          live
        </div>
      </div>

      {/* Body */}
      <div style={{ display: 'flex', flex: 1, minHeight: 0 }}>

        {/* Left sidebar */}
        <div style={{
          width: 210,
          flexShrink: 0,
          borderRight: '0.5px solid #1e2130',
          background: '#10131a',
          padding: '14px 12px',
          display: 'flex',
          flexDirection: 'column',
          gap: 16,
          overflowY: 'auto',
        }}>
          <div>
            <div style={labelStyle}>Sources</div>
            <SourcePanel
              sources={sources}
              selectedId={selectedSourceId}
              onSelect={setSelectedSourceId}
            />
          </div>

          <div>
            <div style={labelStyle}>Pipeline</div>
            <PipelineSteps
              totalEntries={stats?.totalEntries ?? 0}
              totalAlerts={stats ? stats.countByError + stats.countByCritical : 0}
            />
          </div>

          <div style={{ marginTop: 'auto' }}>
            <div style={labelStyle}>Stats</div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 6 }}>
              <StatCard label="ingested" value={(stats?.totalEntries ?? 0).toLocaleString()} />
              <StatCard label="alerts" value={String(totalAlerts)} danger={totalAlerts > 0} />
            </div>
          </div>
        </div>

        {/* Right — log feed */}
        <div style={{ flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0 }}>
          <LogFeed
            entries={entries ?? []}
            loading={entriesLoading}
          />
          <AlertBanner alerts={alerts ?? []} />
        </div>
      </div>

      <style>{`
        @keyframes blink { 0%,100%{opacity:1} 50%{opacity:0.3} }
        * { box-sizing: border-box; margin: 0; padding: 0; }
        ::-webkit-scrollbar { width: 4px; }
        ::-webkit-scrollbar-track { background: transparent; }
        ::-webkit-scrollbar-thumb { background: #1e2130; border-radius: 2px; }
        input::placeholder { color: #4a5168; }
      `}</style>
    </div>
  )
}

const labelStyle: React.CSSProperties = {
  fontSize: 11,
  color: '#4a5168',
  letterSpacing: '0.5px',
  textTransform: 'uppercase',
  marginBottom: 6,
}

function StatCard({ label, value, danger }: { label: string; value: string; danger?: boolean }) {
  return (
    <div style={{
      background: '#161925',
      borderRadius: 8,
      padding: '8px 10px',
      border: '0.5px solid #1e2130',
    }}>
      <div style={{ fontSize: 11, color: '#4a5168' }}>{label}</div>
      <div style={{
        fontSize: 18, fontWeight: 500, marginTop: 2,
        color: danger ? '#E24B4A' : '#c4c8d4',
      }}>
        {value}
      </div>
    </div>
  )
}
