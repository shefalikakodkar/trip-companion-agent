const SAFE_METHODS = new Set(['GET', 'HEAD', 'OPTIONS', 'TRACE'])

type CsrfResponse = { token?: string }

async function getCsrfToken(): Promise<string> {
  const response = await fetch('/api/auth/csrf', {
    method: 'GET',
    credentials: 'same-origin',
    headers: { Accept: 'application/json' }
  })

  if (!response.ok) {
    throw new Error(`Could not obtain CSRF token (HTTP ${response.status})`)
  }

  const payload: CsrfResponse = await response.json()
  if (!payload.token) {
    throw new Error('The server did not return a CSRF token')
  }

  return payload.token
}

/**
 * Same-origin API helper that attaches Spring Security's CSRF token to every
 * state-changing request. The token is fetched just-in-time so it is not
 * cached across sign-in, logout, or session changes.
 */
export async function apiFetch(input: RequestInfo | URL, init: RequestInit = {}): Promise<Response> {
  const method = (init.method ?? 'GET').toUpperCase()
  const headers = new Headers(init.headers)

  if (!SAFE_METHODS.has(method)) {
    headers.set('X-XSRF-TOKEN', await getCsrfToken())
  }

  return fetch(input, {
    ...init,
    method,
    headers,
    credentials: init.credentials ?? 'same-origin'
  })
}
