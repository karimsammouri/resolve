import type { AuthResponse, CsrfToken, LoginRequest } from '@/types/auth'

export async function login(request: LoginRequest, csrfToken: CsrfToken): Promise<AuthResponse> {
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      [csrfToken.headerName]: csrfToken.token,
    },
    body: JSON.stringify(request),
  })

  if (response.status === 401) {
    throw new Error('Invalid email or password.')
  }

  if (!response.ok) {
    throw new Error('Unable to log in. Please try again.')
  }

  return response.json()
}

export async function logout(csrfToken: CsrfToken): Promise<void> {
  const response = await fetch('/api/auth/logout', {
    method: 'POST',
    headers: {
      [csrfToken.headerName]: csrfToken.token,
    },
  })

  if (!response.ok) {
    throw new Error('Unable to log out. Please try again.')
  }
}

export async function fetchCurrentUser(): Promise<AuthResponse | null> {
  const response = await fetch('/api/auth/me')

  if (response.status === 401) {
    return null
  }

  if (!response.ok) {
    throw new Error('Unable to retrieve authenticated user.')
  }

  return response.json()
}

export async function fetchCsrfToken(): Promise<CsrfToken> {
  const response = await fetch('/api/auth/csrf')

  if (!response.ok) {
    throw new Error('Unable to retrieve CSRF token.')
  }

  return response.json()
}
