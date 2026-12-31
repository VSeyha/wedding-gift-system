import { defineStore } from 'pinia'
import { resolveApiBase, type LoginResponse, type OperatorProfile } from '~/types/wedding'

const TOKEN_STORAGE_KEY = 'wedding_gift_operator_token'
const PROFILE_STORAGE_KEY = 'wedding_gift_operator_profile'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(null)
  const operator = ref<OperatorProfile | null>(null)
  const initialized = ref(false)
  const sessionVerified = ref(false)

  const isAuthenticated = computed(() => Boolean(token.value))
  const isAdmin = computed(() => operator.value?.role?.toUpperCase() === 'ADMIN')

  function hydrate() {
    if (initialized.value || typeof window === 'undefined') return
    token.value = localStorage.getItem(TOKEN_STORAGE_KEY)
    const rawProfile = localStorage.getItem(PROFILE_STORAGE_KEY)
    if (rawProfile) {
      try {
        operator.value = JSON.parse(rawProfile) as OperatorProfile
      } catch {
        operator.value = null
      }
    }
    initialized.value = true
  }

  async function login(username: string, password: string): Promise<OperatorProfile> {
    const config = useRuntimeConfig()
    const apiBase = resolveApiBase(config.public)
    const res = await $fetch<LoginResponse>(`${apiBase}/api/auth/login`, {
      method: 'POST',
      body: { username: username.trim(), password },
    })

    token.value = res.token
    operator.value = res.operator
    initialized.value = true
    sessionVerified.value = true

    if (typeof window !== 'undefined') {
      localStorage.setItem(TOKEN_STORAGE_KEY, res.token)
      localStorage.setItem(PROFILE_STORAGE_KEY, JSON.stringify(res.operator))
    }

    return res.operator
  }

  async function verifySession(): Promise<boolean> {
    hydrate()
    if (!token.value) return false

    const config = useRuntimeConfig()
    const apiBase = resolveApiBase(config.public)
    try {
      const profile = await $fetch<OperatorProfile>(`${apiBase}/api/auth/me`, {
        headers: {
          Authorization: `Bearer ${token.value}`,
        },
      })
      operator.value = profile
      sessionVerified.value = true
      if (typeof window !== 'undefined') {
        localStorage.setItem(PROFILE_STORAGE_KEY, JSON.stringify(profile))
      }
      return true
    } catch {
      logout()
      return false
    }
  }

  function logout() {
    token.value = null
    operator.value = null
    sessionVerified.value = false
    if (typeof window !== 'undefined') {
      localStorage.removeItem(TOKEN_STORAGE_KEY)
      localStorage.removeItem(PROFILE_STORAGE_KEY)
    }
  }

  function getAuthHeaders(): Record<string, string> {
    hydrate()
    if (!token.value) return {}
    return {
      Authorization: `Bearer ${token.value}`,
    }
  }

  return {
    token,
    operator,
    initialized,
    sessionVerified,
    isAuthenticated,
    isAdmin,
    hydrate,
    login,
    verifySession,
    logout,
    getAuthHeaders,
  }
})
