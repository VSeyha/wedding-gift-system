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
              <v-icon icon="mdi-map-marker" size="30" color="#8A6112" />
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
  background-color: #F2F3D7;
  background-image: url('/images/bg-background.jpg');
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
  padding: clamp(58px, 8vh, 96px) clamp(88px, 11vw, 172px) clamp(58px, 8vh, 96px);
}

.display-welcome {
  font-size: clamp(1.3rem, 2.2vw, 2.15rem);
  font-weight: 700;
  color: #233D15;
  line-height: 1.55;
  text-shadow: 0 2px 10px rgba(242, 243, 215, 0.95);
}

.display-welcome-sub {
  font-size: clamp(0.95rem, 1.35vw, 1.35rem);
  color: #4A692C;
  margin-top: 2px;
  font-weight: 600;
  text-shadow: 0 1px 8px rgba(242, 243, 215, 0.95);
}

.couple-banner {
  padding: clamp(8px, 1.1vh, 14px) clamp(24px, 3.5vw, 48px);
  border-radius: 999px;
  background: linear-gradient(135deg, rgba(37, 62, 23, 0.94) 0%, rgba(59, 94, 40, 0.94) 100%);
  border: 1.5px solid #C89D3C;
  box-shadow: 0 10px 26px rgba(37, 62, 23, 0.24);
}

.couple-primary {
  font-size: clamp(1.3rem, 2.3vw, 2.25rem);
  font-weight: 800;
  color: #FFE89E;
  line-height: 1.55;
  text-shadow: 0 2px 10px rgba(18, 34, 10, 0.45);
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
  color: #1C3410;
  line-height: 1.45;
  letter-spacing: -0.2px;
  word-break: break-word;
  text-shadow: 0 3px 16px rgba(242, 243, 215, 0.96);
}

.gift-amount-frame {
  padding: clamp(12px, 1.8vw, 24px) clamp(32px, 5vw, 72px);
  border-radius: 24px;
  background: linear-gradient(135deg, #253E17 0%, #3B5E28 100%);
  border: 2px solid #C89D3C;
  box-shadow: 0 18px 40px rgba(37, 62, 23, 0.28);
}

.gift-amount {
  font-size: clamp(2.4rem, 5.4vw, 5.2rem);
  font-weight: 800;
  color: #FFE89E;
  letter-spacing: 0.5px;
  line-height: 1.1;
  text-shadow: 0 3px 12px rgba(14, 28, 8, 0.35);
}

.guest-location {
  font-size: clamp(1.3rem, 2.3vw, 2.2rem);
  font-weight: 700;
  color: #2A481A;
  text-shadow: 0 2px 10px rgba(242, 243, 215, 0.95);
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
  box-shadow: 0 8px 20px rgba(37, 62, 23, 0.22);
}

.badge-groom {
  background: linear-gradient(135deg, #1E4D6B 0%, #13344A 100%);
  border: 1.5px solid rgba(255, 255, 255, 0.72);
}

.badge-bride {
  background: linear-gradient(135deg, #9C3658 0%, #76223F 100%);
  border: 1.5px solid rgba(255, 255, 255, 0.72);
}

.guest-timestamp {
  font-size: clamp(0.9rem, 1.1vw, 1.1rem);
  color: #4D643D;
  font-weight: 600;
  text-shadow: 0 1px 6px rgba(242, 243, 215, 0.95);
}

.welcome-monogram {
  width: 112px;
  height: 112px;
  border-radius: 50%;
  background: linear-gradient(135deg, #253E17 0%, #3B5E28 100%);
  border: 2.5px solid #C89D3C;
  box-shadow: 0 12px 30px rgba(37, 62, 23, 0.28);
}

.welcome-title {
  font-size: clamp(1.75rem, 3.5vw, 3.2rem);
  font-weight: 800;
  color: #1F3913;
  line-height: 1.55;
  text-shadow: 0 2px 14px rgba(242, 243, 215, 0.96);
}

.welcome-subtitle {
  font-size: clamp(1.2rem, 2vw, 1.95rem);
  color: #7D5B14;
  font-weight: 700;
  text-shadow: 0 2px 10px rgba(242, 243, 215, 0.95);
}

.white-hairline {
  width: clamp(150px, 28vw, 380px);
  height: 2px;
  background: linear-gradient(90deg, transparent, #8A9A5B, #C89D3C, #8A9A5B, transparent);
}

.display-blessing {
  font-size: clamp(1.1rem, 1.9vw, 1.85rem);
  font-weight: 600;
  color: #233D15;
  line-height: 1.6;
  text-shadow: 0 2px 10px rgba(242, 243, 215, 0.95);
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
  background: rgba(37, 62, 23, 0.92);
  color: #FFE89E;
  font-size: 0.78rem;
  border: 1px solid rgba(200, 157, 60, 0.7);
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
