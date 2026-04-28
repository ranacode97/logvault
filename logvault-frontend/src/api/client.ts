import type { DashboardStats, LogEntry, Alert, LogSource } from '../types'

const BASE = '/api/v1'

async function get<T>(path: string): Promise<T> {
  const res = await fetch(`${BASE}${path}`)
  if (!res.ok) throw new Error(`API error ${res.status}: ${path}`)
  return res.json()
}

export const api = {
  /** Fetch summary stats + sources */
  getDashboard: () => get<DashboardStats>('/dashboard'),

  /** Fetch recent log entries with optional filters */
  getEntries: (params?: {
    severity?: string
    sourceId?: number
    search?: string
    limit?: number
  }) => {
    const q = new URLSearchParams()
    if (params?.severity) q.set('severity', params.severity)
    if (params?.sourceId) q.set('sourceId', String(params.sourceId))
    if (params?.search)   q.set('search', params.search)
    if (params?.limit)    q.set('limit', String(params.limit))
    return get<LogEntry[]>(`/entries?${q.toString()}`)
  },

  /** Fetch recent alerts */
  getAlerts: () => get<Alert[]>('/alerts'),

  /** List all sources */
  getSources: () => get<LogSource[]>('/sources'),

  /** Push a raw log line manually (useful for testing) */
  ingest: (sourceId: number, message: string) =>
    fetch(`${BASE}/ingest/${sourceId}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message }),
    }).then(r => r.json()),
}
