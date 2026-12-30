<template>
  <div class="display-root d-flex align-center justify-center">
    <div class="display-stage d-flex flex-column justify-space-between text-center">
      <!-- Top Wedding Banner with Groom & Bride Names -->
      <header class="pt-2">
        <h1 class="display-welcome" :class="isKhmer ? 'font-khmer-moul' : 'font-serif-wedding'">
          {{ t('display.welcomePrimary') }}
        </h1>
        <div class="display-welcome-sub" :class="isKhmer ? 'font-serif-wedding' : 'font-khmer-moul'">
          {{ t('display.welcomeSecondary') }}
        </div>

        <div class="couple-banner d-inline-flex flex-column align-center mt-3">
          <div class="couple-primary d-inline-flex align-center justify-center flex-wrap ga-3" :class="isKhmer ? 'font-khmer-moul' : 'font-serif-wedding'">
            <span>{{ t('display.groomNamePrimary') }}</span>
            <v-icon icon="mdi-heart" size="24" color="#FFE89E" />
            <span>{{ t('display.brideNamePrimary') }}</span>
          </div>
          <div class="couple-secondary" :class="isKhmer ? 'font-serif-wedding' : 'font-khmer-moul'">
            {{ t('display.groomNameSecondary') }} &amp; {{ t('display.brideNameSecondary') }}
          </div>
        </div>
      </header>

      <!-- Main Stage: Latest Guest OR Welcome Guest -->
      <main class="flex-grow-1 d-flex align-center justify-center py-3">
        <Transition name="guest-reveal" mode="out-in">
          <div v-if="showLatestGuest && gift" :key="transitionKey" class="guest-stage w-100">
            <div class="guest-name">
              {{ gift.name }}
            </div>

            <div class="gift-amount-frame d-inline-flex align-center justify-center my-4 my-md-5">
              <span class="gift-amount">
                {{ formatGiftAmount(gift.amount, gift.currency) }}
              </span>
            </div>

            <div class="guest-location d-flex align-center justify-center ga-2 mb-4">
              <v-icon icon="mdi-map-marker" size="30" color="#FFE89E" />
              <span>{{ gift.guestFrom }}</span>
            </div>

            <div class="d-flex flex-column align-center ga-3">
              <div
                class="guest-type-badge"
                :class="gift.guestType === 'GROOM' ? 'badge-groom' : 'badge-bride'"
              >
                <span>
                  {{ gift.guestType === 'GROOM' ? t('display.groomBadgePrimary') : t('display.brideBadgePrimary') }}
                </span>
                <span class="mx-3" style="opacity: 0.6">•</span>
                <span>
                  {{ gift.guestType === 'GROOM' ? t('display.groomBadgeSecondary') : t('display.brideBadgeSecondary') }}
                </span>
              </div>

              <div class="guest-timestamp">
                {{ formatDateTime(gift.createdAt) }}
              </div>
            </div>
          </div>

          <div v-else key="display-welcome-guest" class="welcome-stage">
            <div class="welcome-monogram mx-auto mb-5 d-flex align-center justify-center">
              <v-icon icon="mdi-heart-multiple-outline" size="60" color="#FFE89E" />
            </div>
            <div class="welcome-title" :class="isKhmer ? 'font-khmer-moul' : 'font-serif-wedding'">
              {{ t('display.waitingPrimary') }}
            </div>
            <div class="welcome-subtitle mt-3" :class="isKhmer ? 'font-serif-wedding' : 'font-khmer-moul'">
              {{ t('display.waitingSecondary') }}
            </div>
          </div>
        </Transition>
      </main>

      <!-- Bottom Khmer Blessing -->
      <footer class="pb-2">
        <div class="white-hairline mx-auto mb-3" />
        <p class="display-blessing font-khmer-moul mb-0">
          {{ t('display.blessing') }}
        </p>
      </footer>
    </div>

    <!-- Non-intrusive reconnecting indicator (zero admin controls) -->
    <div v-if="wsStatus !== 'connected'" class="reconnecting-dot" aria-live="polite">
      <span class="pulse-dot" />
      <span>{{ t('ws.reconnecting') }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  formatDateTime,
  formatGiftAmount,
  type DisplayMode,
  type LatestWeddingGift,
  type WebSocketStatus,
} from '~/types/wedding'

const props = withDefaults(
  defineProps<{
    gift: LatestWeddingGift | null
    wsStatus: WebSocketStatus
    displayMode?: DisplayMode
    version?: number
  }>(),
  {
    displayMode: 'LATEST_GUEST',
  }
)

const { t, isKhmer } = useI18n()

const showLatestGuest = computed(() => props.displayMode === 'LATEST_GUEST' && Boolean(props.gift))

const transitionKey = computed(() =>
  showLatestGuest.value && props.gift
    ? `${props.gift.id}-${props.gift.name}-${props.gift.amount}-${props.gift.currency}-${props.gift.guestFrom}-${props.gift.guestType}-${props.version ?? 0}`
    : 'welcome'
)
</script>

<style scoped>
.display-root {
  min-height: 100vh;
  width: 100vw;
  background-color: #043312;
  background-image: url('/images/display-bg-kbach-khmer.svg');
  background-size: 100% 100%;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
  overflow: hidden;
  user-select: none;
}

.display-stage {
  width: 100%;
  min-height: 100vh;
  padding: clamp(74px, 10.5vh, 118px) clamp(96px, 12vw, 180px) clamp(74px, 10.5vh, 118px);
}

.display-welcome {
  font-size: clamp(1.3rem, 2.2vw, 2.15rem);
  font-weight: 700;
  color: #FFFFFF;
  line-height: 1.55;
  text-shadow: 0 3px 16px rgba(4, 42, 58, 0.45);
}

.display-welcome-sub {
  font-size: clamp(0.95rem, 1.35vw, 1.35rem);
  color: rgba(255, 255, 255, 0.9);
  margin-top: 2px;
  font-weight: 600;
  text-shadow: 0 2px 10px rgba(4, 42, 58, 0.4);
}

.couple-banner {
  padding: clamp(8px, 1.1vh, 14px) clamp(24px, 3.5vw, 48px);
  border-radius: 999px;
  background: rgba(3, 42, 16, 0.56);
  backdrop-filter: blur(6px);
  border: 1.5px solid rgba(255, 232, 158, 0.78);
  box-shadow: 0 10px 26px rgba(2, 26, 10, 0.35);
}

.couple-primary {
  font-size: clamp(1.3rem, 2.3vw, 2.25rem);
  font-weight: 800;
  color: #FFE89E;
  line-height: 1.55;
  text-shadow: 0 2px 12px rgba(3, 35, 48, 0.45);
}

.couple-secondary {
  font-size: clamp(0.9rem, 1.3vw, 1.28rem);
  font-weight: 600;
  color: #FFFFFF;
  letter-spacing: 0.6px;
  margin-top: 2px;
  opacity: 0.95;
}

.guest-name {
  font-family: 'Plus Jakarta Sans', 'Khmer OS Muol Light', 'Khmer OS Muol', 'Moul', 'Noto Sans Khmer', sans-serif;
  font-size: clamp(2.4rem, 5.4vw, 5.2rem);
  font-weight: 700;
  color: #FFFFFF;
  line-height: 1.45;
  letter-spacing: -0.2px;
  word-break: break-word;
  text-shadow: 0 6px 24px rgba(4, 42, 58, 0.45);
}

.gift-amount-frame {
  padding: clamp(12px, 1.8vw, 24px) clamp(32px, 5vw, 72px);
  border-radius: 24px;
  background: rgba(2, 36, 13, 0.68);
  backdrop-filter: blur(8px);
  border: 2px solid rgba(255, 232, 158, 0.88);
  box-shadow: 0 18px 42px rgba(1, 24, 9, 0.45);
}

.gift-amount {
  font-size: clamp(2.4rem, 5.4vw, 5.2rem);
  font-weight: 800;
  color: #FFE89E;
  letter-spacing: 0.5px;
  line-height: 1.1;
  text-shadow: 0 3px 12px rgba(0, 0, 0, 0.25);
}

.guest-location {
  font-size: clamp(1.3rem, 2.3vw, 2.2rem);
  font-weight: 600;
  color: #FFFFFF;
  text-shadow: 0 3px 14px rgba(4, 42, 58, 0.45);
}

.guest-type-badge {
  display: inline-flex;
  align-items: center;
  padding: 10px 30px;
  border-radius: 999px;
  font-size: clamp(0.95rem, 1.4vw, 1.3rem);
  font-weight: 700;
  letter-spacing: 0.8px;
  color: #FFFFFF;
  box-shadow: 0 8px 22px rgba(3, 35, 48, 0.32);
}

.badge-groom {
  background: linear-gradient(135deg, #0D4B66 0%, #073347 100%);
  border: 1.5px solid rgba(255, 255, 255, 0.72);
}

.badge-bride {
  background: linear-gradient(135deg, #A12B54 0%, #781B3C 100%);
  border: 1.5px solid rgba(255, 255, 255, 0.72);
}

.guest-timestamp {
  font-size: clamp(0.9rem, 1.1vw, 1.1rem);
  color: rgba(255, 255, 255, 0.9);
  font-weight: 500;
  text-shadow: 0 2px 8px rgba(4, 42, 58, 0.4);
}

.welcome-monogram {
  width: 112px;
  height: 112px;
  border-radius: 50%;
  background: rgba(3, 42, 16, 0.56);
  backdrop-filter: blur(6px);
  border: 2px solid rgba(255, 232, 158, 0.85);
  box-shadow: 0 12px 32px rgba(2, 26, 10, 0.38);
}

.welcome-title {
  font-size: clamp(1.75rem, 3.5vw, 3.2rem);
  font-weight: 800;
  color: #FFFFFF;
  line-height: 1.55;
  text-shadow: 0 5px 22px rgba(4, 42, 58, 0.45);
}

.welcome-subtitle {
  font-size: clamp(1.2rem, 2vw, 1.95rem);
  color: #FFE89E;
  font-weight: 600;
  text-shadow: 0 3px 14px rgba(4, 42, 58, 0.45);
}

.white-hairline {
  width: clamp(150px, 28vw, 380px);
  height: 1.5px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.85), transparent);
}

.display-blessing {
  font-size: clamp(1.1rem, 1.9vw, 1.85rem);
  font-weight: 600;
  color: #FFFFFF;
  line-height: 1.6;
  text-shadow: 0 3px 14px rgba(4, 42, 58, 0.45);
}

.reconnecting-dot {
  position: fixed;
  bottom: 14px;
  right: 18px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(3, 36, 14, 0.85);
  color: #FFE89E;
  font-size: 0.78rem;
  border: 1px solid rgba(255, 232, 158, 0.55);
}

.pulse-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #F5B041;
  animation: pulse 1.4s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.35; transform: scale(0.8); }
}
</style>
