export type UserRole = 'AGENT' | 'ADMINISTRATOR'

export interface LoginRequest {
  email: string
  password: string
}

export interface AuthResponse {
  name: string
  email: string
  role: UserRole
}

export interface CsrfToken {
  headerName: string
  parameterName: string
  token: string
}
