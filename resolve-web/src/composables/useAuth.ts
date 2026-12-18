import { computed, readonly, ref } from 'vue'
import {
  fetchCsrfToken,
  fetchCurrentUser,
  login as loginRequest,
  logout as logoutRequest,
} from '@/api/auth'
import type { AuthResponse, CsrfToken, LoginRequest } from '@/types/auth'

const user = ref<AuthResponse | null>(null)
const csrfToken = ref<CsrfToken | null>(null)
const isInitialized = ref(false)

const isAuthenticated = computed(() => user.value != null)
const isAdministrator = computed(() => user.value?.role === 'ADMINISTRATOR')

async function initializeAuth(): Promise<void> {
  if (isInitialized.value) {
    return
  }

  user.value = await fetchCurrentUser()
  isInitialized.value = true
}

async function login(request: LoginRequest): Promise<void> {
  const initialCsrfToken = await fetchCsrfToken()

  const authenticatedUser = await loginRequest(request, initialCsrfToken)

  user.value = authenticatedUser
  csrfToken.value = null
  isInitialized.value = true
}

async function logout(): Promise<void> {
  const token = await fetchCsrfToken()
  await logoutRequest(token)

  user.value = null
  csrfToken.value = null
  isInitialized.value = true
}

async function getCsrfToken(): Promise<CsrfToken> {
  if (!csrfToken.value) {
    csrfToken.value = await fetchCsrfToken()
  }

  return csrfToken.value
}

export function useAuth() {
  return {
    user: readonly(user),
    isInitialized: readonly(isInitialized),
    isAuthenticated,
    isAdministrator,
    initializeAuth,
    login,
    logout,
    getCsrfToken,
  }
}
