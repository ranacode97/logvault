export type Severity = 'INFO' | 'WARN' | 'ERROR' | 'CRITICAL'

export interface LogSource {
  id: number
  name: string
  type: string
  active: boolean
  healthPercent: number
  totalEntries: number
  lastReceivedAt: string | null
}

export interface LogEntry {
  id: number
  source: string
  severity: Severity
  message: string
  timestamp: string
}

export interface Alert {
  id: number
  source: string
  severity: Severity
  message: string
  firedAt: string
  acknowledged: boolean
}

export interface DashboardStats {
  totalEntries: number
  countByInfo: number
  countByWarn: number
  countByError: number
  countByCritical: number
  unacknowledgedAlerts: number
  sources: LogSource[]
}
