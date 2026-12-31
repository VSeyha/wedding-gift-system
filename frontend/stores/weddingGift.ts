import { defineStore } from 'pinia'
import type {
  DashboardStats,
  DisplayMode,
  LatestWeddingGift,
  WebSocketStatus,
  WeddingGift,
  WeddingGiftPage,
  WeddingGiftWebSocketEvent,
} from '~/types/wedding'

export const useWeddingGiftStore = defineStore('weddingGift', () => {
  const latestGift = ref<LatestWeddingGift | null>(null)
  const latestGiftVersion = ref(0)
  const displayMode = ref<DisplayMode>('LATEST_GUEST')
  const recentGifts = ref<WeddingGift[]>([])
  const giftsPage = ref<WeddingGiftPage>({
    items: [],
    page: 0,
    size: 20,
    totalElements: 0,
    totalPages: 0,
  })
  const dashboardStats = ref<DashboardStats>({
    totalGifts: 0,
    groomGuests: 0,
    brideGuests: 0,
    totalUsd: null,
    totalKhr: null,
    todayGifts: 0,
    groomTotalUsd: null,
    groomTotalKhr: null,
    brideTotalUsd: null,
    brideTotalKhr: null,
    todayUsd: null,
    todayKhr: null,
    cashGifts: 0,
    qrGifts: 0,
    cashTotalUsd: null,
    cashTotalKhr: null,
    qrTotalUsd: null,
    qrTotalKhr: null,
    canViewFinancialTotals: false,
  })

  const wsStatus = ref<WebSocketStatus>('disconnected')
  const lastWsEventAt = ref<string | null>(null)

  function setLatestGift(gift: LatestWeddingGift | null) {
    latestGift.value = gift
    latestGiftVersion.value++
  }

  function setDisplayModeState(mode: DisplayMode) {
    displayMode.value = mode
    latestGiftVersion.value++
  }

  function applyWebSocketEvent(message: WeddingGiftWebSocketEvent) {
    lastWsEventAt.value = new Date().toISOString()
    if (message.displayMode) {
      displayMode.value = message.displayMode
    }
    if (message.event === 'DISPLAY_MODE_CHANGED') {
      if (message.displayMode === 'LATEST_GUEST' && message.data) {
        setLatestGift(message.data)
      } else {
        latestGiftVersion.value++
      }
      return
    }
    if (
      message.event === 'WEDDING_GIFT_CREATED' ||
      message.event === 'WEDDING_GIFT_UPDATED' ||
      message.event === 'WEDDING_GIFT_DELETED' ||
      message.event === 'WEDDING_GIFT_DISPLAY_SELECTED'
    ) {
      if (
        message.event === 'WEDDING_GIFT_CREATED' ||
        message.event === 'WEDDING_GIFT_DISPLAY_SELECTED'
      ) {
        displayMode.value = 'LATEST_GUEST'
      }
      setLatestGift(message.data ?? null)
    }
  }

  function setRecentGifts(items: WeddingGift[]) {
    recentGifts.value = items
  }

  function setGiftsPage(page: WeddingGiftPage) {
    giftsPage.value = page
  }

  function setDashboardStats(stats: DashboardStats) {
    dashboardStats.value = stats
  }

  function setWsStatus(status: WebSocketStatus) {
    wsStatus.value = status
  }

  return {
    latestGift,
    latestGiftVersion,
    displayMode,
    recentGifts,
    giftsPage,
    dashboardStats,
    wsStatus,
    lastWsEventAt,
    setLatestGift,
    setDisplayModeState,
    applyWebSocketEvent,
    setRecentGifts,
    setGiftsPage,
    setDashboardStats,
    setWsStatus,
  }
})
