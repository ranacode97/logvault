const BASE = '/api/v1'

async function get(path) {
  const res = await fetch(`${BASE}${path}`)
  if (!res.ok) throw new Error(`API error ${res.status}: ${path}`)
  return res.json()
}

export const api = {
  getDashboard: () => get('/dashboard'),

  getEntries: ({ severity, sourceId, search, limit = 100 } = {}) => {
    const q = new URLSearchParams()
    if (severity) q.set('severity', severity)
    if (sourceId) q.set('sourceId', sourceId)
    if (search)   q.set('search', search)
    if (limit)    q.set('limit', limit)
    return get(`/entries?${q.toString()}`)
  },

  getAlerts: () => get('/alerts'),

  getSources: () => get('/sources'),
}
