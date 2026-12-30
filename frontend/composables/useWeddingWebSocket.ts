import { Client } from '@stomp/stompjs'
import { resolveWsUrl, type WeddingGiftWebSocketEvent } from '~/types/wedding'
import { useWeddingGiftStore } from '~/stores/weddingGift'
import { useWeddingGift } from '~/composables/useWeddingGift'

export interface UseWeddingWebSocketOptions {
  onEvent?: (event: WeddingGiftWebSocketEvent) => void
}

export function useWeddingWebSocket(options?: UseWeddingWebSocketOptions) {
  const config = useRuntimeConfig()
  const giftStore = useWeddingGiftStore()
  const { fetchLatestGift, fetchDisplayMode } = useWeddingGift()

  let client: Client | null = null
  let hasConnectedOnce = false

  function connect() {
    if (typeof window === 'undefined') return
    if (client && client.active) return

    const brokerURL = resolveWsUrl(config.public)
    giftStore.setWsStatus('connecting')

    client = new Client({
      brokerURL,
      reconnectDelay: 3000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      debug: () => {
        // Silence noisy STOMP debug logs in production
      },
      onConnect: async () => {
        giftStore.setWsStatus('connected')
        client?.subscribe('/topic/wedding-gifts/latest', (frame) => {
          try {
            const payload = JSON.parse(frame.body) as WeddingGiftWebSocketEvent
            giftStore.applyWebSocketEvent(payload)
            options?.onEvent?.(payload)
          } catch (err) {
            console.warn('Unable to parse WebSocket gift message:', err)
          }
        })

        // Re-sync latest saved record and display mode after initial connect or automatic reconnect
        await Promise.all([fetchLatestGift(), fetchDisplayMode()])
        hasConnectedOnce = true
      },
      onWebSocketClose: () => {
        giftStore.setWsStatus(hasConnectedOnce ? 'connecting' : 'disconnected')
      },
      onStompError: (frame) => {
        console.warn('STOMP broker error:', frame.headers['message'])
        giftStore.setWsStatus('connecting')
      },
      onWebSocketError: () => {
        giftStore.setWsStatus('connecting')
      },
    })

    client.activate()
  }

  function disconnect() {
    if (client) {
      client.deactivate()
      client = null
    }
    giftStore.setWsStatus('disconnected')
  }

  onMounted(() => {
    connect()
  })

  onBeforeUnmount(() => {
    disconnect()
  })

  return {
    wsStatus: computed(() => giftStore.wsStatus),
    connect,
    disconnect,
  }
}
