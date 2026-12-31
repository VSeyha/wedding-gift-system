export type WeddingCurrency = 'USD' | 'KHR'

export type WeddingGuestType = 'GROOM' | 'BRIDE'

export type WeddingPaymentMethod = 'CASH' | 'QR'

export type WebSocketStatus = 'connected' | 'connecting' | 'disconnected'

export type DisplayMode = 'LATEST_GUEST' | 'WELCOME'

export interface DisplayModeResponse {
  mode: DisplayMode
}

export interface OperatorProfile {
  id: number
  username: string
  fullName: string
  role: string
}

export interface LoginResponse {
  token: string
  tokenType: string
  expiresInMs: number
  operator: OperatorProfile
}

export interface WeddingGift {
  id: number
  name: string
  currency: WeddingCurrency
  amount: number
  guestFrom: string
  guestType: WeddingGuestType
  paymentMethod: WeddingPaymentMethod
  clientRequestId: string
  createdAt: string
  updatedAt: string
  createdBy: number | null
  updatedBy: number | null
}

export interface LatestWeddingGift {
  id: number
  name: string
  currency: WeddingCurrency
  amount: number
  guestFrom: string
  guestType: WeddingGuestType
  createdAt: string
}

export interface CreateWeddingGiftPayload {
  name: string
  currency: WeddingCurrency
  amount: number
  guestFrom: string
  guestType: WeddingGuestType
  paymentMethod: WeddingPaymentMethod
  clientRequestId: string
}

export interface UpdateWeddingGiftPayload {
  name: string
  currency: WeddingCurrency
  amount: number
  guestFrom: string
  guestType: WeddingGuestType
  paymentMethod: WeddingPaymentMethod
}

export interface WeddingGiftPage {
  items: WeddingGift[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface WeddingGiftFilters {
  search?: string
  guestType?: WeddingGuestType | null
  currency?: WeddingCurrency | null
  paymentMethod?: WeddingPaymentMethod | null
  guestFrom?: string
  dateFrom?: string
  dateTo?: string
  page?: number
  size?: number
}

export interface DashboardStats {
  totalGifts: number
  groomGuests: number
  brideGuests: number
  totalUsd: number | null
  totalKhr: number | null
  todayGifts: number
  groomTotalUsd: number | null
  groomTotalKhr: number | null
  brideTotalUsd: number | null
  brideTotalKhr: number | null
  todayUsd: number | null
  todayKhr: number | null
  cashGifts: number
  qrGifts: number
  cashTotalUsd: number | null
  cashTotalKhr: number | null
  qrTotalUsd: number | null
  qrTotalKhr: number | null
  canViewFinancialTotals?: boolean
}

export interface WeddingGiftWebSocketEvent {
  event:
    | 'WEDDING_GIFT_CREATED'
    | 'WEDDING_GIFT_UPDATED'
    | 'WEDDING_GIFT_DELETED'
    | 'DISPLAY_MODE_CHANGED'
    | 'WEDDING_GIFT_DISPLAY_SELECTED'
  data: LatestWeddingGift | null
  displayMode?: DisplayMode
}

/**
 * Generates a RFC 4122 v4 UUID safely on both localhost and plain-HTTP LAN IPs
 * (where crypto.randomUUID may not exist outside secure contexts).
 */
export function generateClientRequestId(): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID()
  }
  const bytes = new Uint8Array(16)
  if (typeof crypto !== 'undefined' && typeof crypto.getRandomValues === 'function') {
    crypto.getRandomValues(bytes)
  } else {
    for (let i = 0; i < 16; i++) {
      bytes[i] = Math.floor(Math.random() * 256)
    }
  }
  bytes[6] = (bytes[6] & 0x0f) | 0x40
  bytes[8] = (bytes[8] & 0x3f) | 0x80
  const hex = Array.from(bytes, (b) => b.toString(16).padStart(2, '0')).join('')
  return `${hex.slice(0, 8)}-${hex.slice(8, 12)}-${hex.slice(12, 16)}-${hex.slice(16, 20)}-${hex.slice(20)}`
}

export function formatGiftAmount(amount: number | string | null | undefined, currency: WeddingCurrency): string {
  const num = Number(amount ?? 0)
  if (currency === 'USD') {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    }).format(num)
  }
  return `${new Intl.NumberFormat('en-US', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 0,
  }).format(Math.round(num))} ៛`
}

export function formatGuestTypeLabel(guestType: WeddingGuestType): string {
  return guestType === 'GROOM' ? 'Groom Guest' : 'Bride Guest'
}

export function formatGuestTypeKhmer(guestType: WeddingGuestType): string {
  return guestType === 'GROOM' ? 'ភ្ញៀវខាងកូនកំលោះ' : 'ភ្ញៀវខាងកូនក្រមុំ'
}

export function formatPaymentMethodLabel(method: WeddingPaymentMethod | null | undefined): string {
  return method === 'QR' ? 'QR' : 'Cash'
}

export function formatPaymentMethodKhmer(method: WeddingPaymentMethod | null | undefined): string {
  return method === 'QR' ? 'QR ធនាគារ' : 'សាច់ប្រាក់'
}

export function formatDateTime(iso: string | null | undefined): string {
  if (!iso) return '—'
  const date = new Date(iso)
  if (Number.isNaN(date.getTime())) return iso
  return new Intl.DateTimeFormat('en-GB', {
    year: 'numeric',
    month: 'short',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: true,
  }).format(date)
}

export function resolveApiBase(config: { apiBase?: string; backendPort?: string }): string {
  if (config.apiBase && config.apiBase.trim().length > 0) {
    return config.apiBase.replace(/\/$/, '')
  }
  if (typeof window !== 'undefined') {
    const protocol = window.location.protocol === 'https:' ? 'https:' : 'http:'
    const host = window.location.hostname || 'localhost'
    const port = config.backendPort || '8080'
    return `${protocol}//${host}:${port}`
  }
  return 'http://localhost:8080'
}

export function resolveWsUrl(config: { wsUrl?: string; apiBase?: string; backendPort?: string }): string {
  if (config.wsUrl && config.wsUrl.trim().length > 0) {
    return config.wsUrl
  }
  const apiBase = resolveApiBase(config)
  const wsBase = apiBase.replace(/^http:/, 'ws:').replace(/^https:/, 'wss:')
  return `${wsBase}/ws`
}
