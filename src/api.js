import i18n from './i18n.js'

const configuredApiUrl = (import.meta.env.VITE_API_URL || '').trim().replace(/\/$/, '')
const localApiHost = value => {
  try { return ['localhost', '127.0.0.1', '::1'].includes(new URL(value).hostname) }
  catch { return false }
}
const API_URL = import.meta.env.DEV
  ? configuredApiUrl || '/api'
  : configuredApiUrl
    ? (configuredApiUrl.endsWith('/api') ? configuredApiUrl : `${configuredApiUrl}/api`)
    : ''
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
    throw new Error('Production API configuration must use a public HTTPS URL.')
  }

  if (!API_URL) throw new Error('Marketplace API is not configured.')

  const headers = new Headers(options.headers || {})
  const token = getToken()

  if (token) headers.set('Authorization', `Bearer ${token}`)
  const requestOptions = { ...options, headers }

  if (options.body && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json')
    requestOptions.body = JSON.stringify(options.body)
  }

  let response

  try {
    response = await fetch(`${API_URL}${path}`, requestOptions)
  } catch {
    throw new Error(i18n.t('errors.network'))
  }

  if (response.status === 204) return null

  const body = await response.json().catch(() => ({}))

  if (!response.ok) {
    let message

    if (response.status === 401) {
      if (path.includes('/auth/login')) {
        message = body.error || i18n.t('errors.invalidCredentials')
      } else {
        if (token) setToken(null)
        message = token
          ? i18n.t('errors.sessionExpired')
          : i18n.t('errors.signIn')
      }
    } else if (response.status === 403) {
      message = i18n.t('errors.permission')
    } else if (response.status === 404) {
      message = i18n.t('errors.notFound')
    } else if (response.status === 409) {
      message = i18n.t('errors.conflict')
    } else if (response.status === 400) {
      message = i18n.t('errors.badRequest')
    } else if (response.status >= 500) {
      message = i18n.t('errors.server')
    } else {
      message = body.error || i18n.t('errors.generic')
    }

    throw new Error(message)
  }

  return body
}

export { API_URL }
