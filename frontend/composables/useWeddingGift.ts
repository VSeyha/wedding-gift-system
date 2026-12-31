import {
  resolveApiBase,
  type CreateWeddingGiftPayload,
  type DashboardStats,
  type DisplayMode,
  type DisplayModeResponse,
  type LatestWeddingGift,
  type UpdateWeddingGiftPayload,
  type WeddingGift,
  type WeddingGiftFilters,
  type WeddingGiftPage,
} from '~/types/wedding'
import { useAuthStore } from '~/stores/auth'
import { useWeddingGiftStore } from '~/stores/weddingGift'

export function useWeddingGift() {
  const config = useRuntimeConfig()
  const router = useRouter()
  const authStore = useAuthStore()
  const giftStore = useWeddingGiftStore()

  const apiBase = resolveApiBase(config.public)

  function handleApiError(err: any): never {
    const status = err?.response?.status ?? err?.statusCode
    if (status === 401) {
      authStore.logout()
      router.push('/login')
    }
    const message =
      err?.data?.message ||
      err?.response?._data?.message ||
      err?.message ||
      'Request failed. Please check the local server connection.'
    throw new Error(message)
  }

  function buildFilterQuery(filters?: WeddingGiftFilters): Record<string, string | number> {
    const query: Record<string, string | number> = {}
    if (!filters) return query
    if (filters.search?.trim()) query.search = filters.search.trim()
    if (filters.guestType) query.guestType = filters.guestType
    if (filters.currency) query.currency = filters.currency
    if (filters.paymentMethod) query.paymentMethod = filters.paymentMethod
    if (filters.guestFrom?.trim()) query.guestFrom = filters.guestFrom.trim()
    if (filters.dateFrom) query.dateFrom = filters.dateFrom
    if (filters.dateTo) query.dateTo = filters.dateTo
    if (typeof filters.page === 'number') query.page = filters.page
    if (typeof filters.size === 'number') query.size = filters.size
    return query
  }

  async function fetchLatestGift(): Promise<LatestWeddingGift | null> {
    try {
      const response = await $fetch.raw<LatestWeddingGift | null>(`${apiBase}/api/wedding-gifts/latest`, {
        method: 'GET',
      })
      const latest = response.status === 204 ? null : (response._data ?? null)
      giftStore.setLatestGift(latest)
      return latest
    } catch (err) {
      // Do not redirect to login from /display on network hiccups
      console.warn('Failed to fetch latest gift:', err)
      return giftStore.latestGift
    }
  }

  async function fetchLocationSuggestions(q?: string, limit = 15): Promise<string[]> {
    try {
      const query: Record<string, string | number> = { limit }
      if (q && q.trim().length > 0) {
        query.q = q.trim()
      }
      return await $fetch<string[]>(`${apiBase}/api/wedding-gifts/locations`, {
        method: 'GET',
        headers: authStore.getAuthHeaders(),
        query,
      })
    } catch {
      return []
    }
  }

  async function fetchDisplayMode(): Promise<DisplayMode> {
    try {
      const res = await $fetch<DisplayModeResponse>(`${apiBase}/api/wedding-gifts/display-mode`, {
        method: 'GET',
      })
      const mode: DisplayMode = res?.mode === 'WELCOME' ? 'WELCOME' : 'LATEST_GUEST'
      giftStore.setDisplayModeState(mode)
      return mode
    } catch (err) {
      console.warn('Failed to fetch display mode:', err)
      return giftStore.displayMode
    }
  }

  async function updateDisplayMode(mode: DisplayMode): Promise<DisplayMode> {
    try {
      const res = await $fetch<DisplayModeResponse>(`${apiBase}/api/wedding-gifts/display-mode`, {
        method: 'PUT',
        headers: authStore.getAuthHeaders(),
        body: { mode },
      })
      giftStore.setDisplayModeState(res.mode)
      return res.mode
    } catch (err) {
      handleApiError(err)
    }
  }

  async function showGiftOnDisplay(id: number | string): Promise<LatestWeddingGift> {
    try {
      const displayed = await $fetch<LatestWeddingGift>(`${apiBase}/api/wedding-gifts/${id}/display`, {
        method: 'POST',
        headers: authStore.getAuthHeaders(),
      })
      giftStore.setDisplayModeState('LATEST_GUEST')
      giftStore.setLatestGift(displayed)
      return displayed
    } catch (err) {
      handleApiError(err)
    }
  }

  async function createGift(payload: CreateWeddingGiftPayload): Promise<WeddingGift> {
    try {
      const created = await $fetch<WeddingGift>(`${apiBase}/api/wedding-gifts`, {
        method: 'POST',
        headers: {
          ...authStore.getAuthHeaders(),
          'X-Client-Request-Id': payload.clientRequestId,
        },
        body: payload,
      })
      return created
    } catch (err) {
      handleApiError(err)
    }
  }

  async function listGifts(filters?: WeddingGiftFilters): Promise<WeddingGiftPage> {
    try {
      const page = await $fetch<WeddingGiftPage>(`${apiBase}/api/wedding-gifts`, {
        method: 'GET',
        headers: authStore.getAuthHeaders(),
        query: buildFilterQuery(filters),
      })
      giftStore.setGiftsPage(page)
      return page
    } catch (err) {
      handleApiError(err)
    }
  }

  async function fetchRecentGifts(limit = 8): Promise<WeddingGift[]> {
    try {
      const page = await $fetch<WeddingGiftPage>(`${apiBase}/api/wedding-gifts`, {
        method: 'GET',
        headers: authStore.getAuthHeaders(),
        query: { page: 0, size: limit },
      })
      giftStore.setRecentGifts(page.items)
      return page.items
    } catch (err) {
      handleApiError(err)
    }
  }

  async function getGiftById(id: number | string): Promise<WeddingGift> {
    try {
      return await $fetch<WeddingGift>(`${apiBase}/api/wedding-gifts/${id}`, {
        method: 'GET',
        headers: authStore.getAuthHeaders(),
      })
    } catch (err) {
      handleApiError(err)
    }
  }

  async function updateGift(id: number | string, payload: UpdateWeddingGiftPayload): Promise<WeddingGift> {
    try {
      return await $fetch<WeddingGift>(`${apiBase}/api/wedding-gifts/${id}`, {
        method: 'PUT',
        headers: authStore.getAuthHeaders(),
        body: payload,
      })
    } catch (err) {
      handleApiError(err)
    }
  }

  async function deleteGift(id: number | string): Promise<void> {
    try {
      await $fetch(`${apiBase}/api/wedding-gifts/${id}`, {
        method: 'DELETE',
        headers: authStore.getAuthHeaders(),
      })
    } catch (err) {
      handleApiError(err)
    }
  }

  async function fetchDashboard(): Promise<DashboardStats> {
    try {
      const stats = await $fetch<DashboardStats>(`${apiBase}/api/wedding-gifts/dashboard`, {
        method: 'GET',
        headers: authStore.getAuthHeaders(),
      })
      giftStore.setDashboardStats(stats)
      return stats
    } catch (err) {
      handleApiError(err)
    }
  }

  async function exportExcel(filters?: WeddingGiftFilters): Promise<void> {
    try {
      const params = new URLSearchParams()
      const query = buildFilterQuery(filters)
      Object.entries(query).forEach(([k, v]) => {
        if (k !== 'page' && k !== 'size') {
          params.set(k, String(v))
        }
      })

      const url = `${apiBase}/api/wedding-gifts/export${params.toString() ? `?${params.toString()}` : ''}`
      const response = await fetch(url, {
        method: 'GET',
        headers: authStore.getAuthHeaders(),
      })

      if (response.status === 401) {
        authStore.logout()
        router.push('/login')
        throw new Error('Authentication expired. Please sign in again.')
      }

      if (!response.ok) {
        throw new Error('Failed to export Excel report.')
      }

      const blob = await response.blob()
      const disposition = response.headers.get('Content-Disposition') || ''
      const match = disposition.match(/filename="?([^"]+)"?/)
      const filename = match?.[1] || `wedding-gifts-${new Date().toISOString().slice(0, 10)}.xlsx`

      const objectUrl = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = objectUrl
      link.download = filename
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(objectUrl)
    } catch (err) {
      handleApiError(err)
    }
  }

  return {
    fetchLatestGift,
    fetchLocationSuggestions,
    fetchDisplayMode,
    updateDisplayMode,
    showGiftOnDisplay,
    createGift,
    listGifts,
    fetchRecentGifts,
    getGiftById,
    updateGift,
    deleteGift,
    fetchDashboard,
    exportExcel,
  }
}
