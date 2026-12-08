const configuredApiUrl = (import.meta.env.VITE_API_URL || '').trim().replace(/\/$/, '')
const localApiHost = value => {
  try { return ['localhost', '127.0.0.1', '::1'].includes(new URL(value).hostname) }
  catch { return false }
}
const API_URL = import.meta.env.DEV ? configuredApiUrl || '/api' : configuredApiUrl
const TOKEN_KEY = 'pinmarket_token'

export function getToken() { return localStorage.getItem(TOKEN_KEY) }
export function setToken(value) {
  if (value) localStorage.setItem(TOKEN_KEY, value)
  else localStorage.removeItem(TOKEN_KEY)
}

export function assetUrl(value) {
  if (!value) return ''
  if (/^https?:\/\//i.test(value)) return value
  if (value.startsWith('/api/')) return `${API_URL}${value.slice(4)}`
  return value
}

export async function api(path, options = {}) {
  if (!import.meta.env.DEV && API_URL && (localApiHost(API_URL) || !API_URL.startsWith('https://'))) {
    throw new Error('Production VITE_API_URL must be a public HTTPS API URL. Localhost and plain HTTP are not allowed.')
  }
  if (!API_URL) throw new Error('Marketplace API is not configured. Set VITE_API_URL and rebuild the frontend.')
  const headers = new Headers(options.headers || {})
  const token = getToken()
  if (token) headers.set('Authorization', `Bearer ${token}`)
  if (options.body && !(options.body instanceof FormData)) headers.set('Content-Type', 'application/json')
  let response
  try {
    response = await fetch(`${API_URL}${path}`, { ...options, headers })
  } catch {
    const localHint = import.meta.env.DEV ? ' Start the Java API with Docker Compose and verify MySQL is running.' : ''
    throw new Error(`Cannot reach the marketplace API at ${API_URL}.${localHint}`)
  }
  if (response.status === 204) return null
  const body = await response.json().catch(() => ({}))
  if (!response.ok) throw new Error(body.error || `Request failed (${response.status})`)
  return body
}

export { API_URL }
