<template>
  <v-card class="preview-card pa-5 pa-md-6 h-100 d-flex flex-column justify-space-between">
    <div class="d-flex flex-wrap align-center justify-space-between ga-2 mb-4">
      <div>
        <div class="text-overline font-weight-bold" style="color: #FFE89E; letter-spacing: 1px">
          {{ t('preview.overline') }}
        </div>
        <div class="text-caption" style="color: rgba(255, 255, 255, 0.86)">
          {{ displayMode === 'WELCOME' ? t('preview.welcomeModeBadge') : t('preview.subtitle') }}
        </div>
      </div>

      <div class="d-flex align-center ga-2">
        <v-btn
          :color="displayMode === 'WELCOME' ? '#FFE89E' : '#FFFFFF'"
          :variant="displayMode === 'WELCOME' ? 'flat' : 'tonal'"
          size="small"
          :loading="togglingMode"
          :prepend-icon="displayMode === 'WELCOME' ? 'mdi-account-star-outline' : 'mdi-hand-wave-outline'"
          class="text-none font-weight-bold"
          :class="displayMode === 'WELCOME' ? 'text-teal-dark' : 'text-white'"
          @click="$emit('toggle-display-mode', displayMode === 'WELCOME' ? 'LATEST_GUEST' : 'WELCOME')"
        >
          {{ displayMode === 'WELCOME' ? t('preview.latestGuestBtn') : t('preview.welcomeBtn') }}
        </v-btn>

        <v-btn
          href="/display"
          target="_blank"
          size="small"
          variant="outlined"
          color="#FFFFFF"
          prepend-icon="mdi-open-in-new"
          class="text-none"
        >
          {{ t('preview.fullDisplay') }}
        </v-btn>
      </div>
    </div>

    <div class="preview-inner flex-grow-1 d-flex flex-column align-center justify-center text-center px-6 py-7">
      <!-- Groom & Bride Couple Banner -->
      <div class="preview-couple-pill mb-4">
        <div
          class="d-inline-flex align-center justify-center flex-wrap ga-2 text-subtitle-1"
          :class="isKhmer ? 'font-khmer-moul' : 'font-weight-bold'"
          style="color: #FFE89E; line-height: 1.55"
        >
          <span>{{ t('display.groomNamePrimary') }}</span>
          <v-icon icon="mdi-heart" size="16" color="#FFE89E" />
          <span>{{ t('display.brideNamePrimary') }}</span>
        </div>
        <div class="text-caption text-white" :class="{ 'font-khmer-moul': !isKhmer }" style="opacity: 0.92">
          {{ t('display.groomNameSecondary') }} &amp; {{ t('display.brideNameSecondary') }}
        </div>
      </div>

      <Transition name="guest-reveal" mode="out-in">
        <div v-if="displayMode === 'LATEST_GUEST' && gift" :key="transitionKey" class="w-100">
          <div class="text-body-2 mb-2" :class="isKhmer ? 'font-khmer-moul' : 'font-serif-wedding'" style="color: rgba(255, 255, 255, 0.92); line-height: 1.55">
            {{ t('preview.welcome') }}
          </div>

          <div class="white-divider mx-auto mb-3" />

          <div class="text-h4 font-weight-bold text-white mb-3 break-word preview-shadow preview-guest-name">
            {{ gift.name }}
          </div>

          <div class="amount-pill d-inline-block px-6 py-2 mb-3">
            <span class="text-h3 font-weight-bold" style="color: #FFE89E">
              {{ formatGiftAmount(gift.amount, gift.currency) }}
            </span>
          </div>

          <div class="d-flex align-center justify-center ga-2 text-body-1 mb-3 text-white preview-shadow">
            <v-icon icon="mdi-map-marker" size="18" color="#FFE89E" />
            <span>{{ gift.guestFrom }}</span>
          </div>

          <div class="mb-3">
            <v-chip
              size="default"
              variant="flat"
              :color="gift.guestType === 'GROOM' ? '#0D4B66' : '#A12B54'"
              class="text-white font-weight-bold px-4"
              style="border: 1px solid rgba(255, 255, 255, 0.7)"
            >
              {{ gift.guestType === 'GROOM' ? t('display.groomBadgePrimary') : t('display.brideBadgePrimary') }}
              <span class="ml-2 font-weight-regular" style="opacity: 0.9">
                ({{ gift.guestType === 'GROOM' ? t('display.groomBadgeSecondary') : t('display.brideBadgeSecondary') }})
              </span>
            </v-chip>
          </div>

          <div class="text-caption" style="color: rgba(255, 255, 255, 0.88)">
            <v-icon icon="mdi-clock-outline" size="14" class="mr-1" />
            {{ formatDateTime(gift.createdAt) }}
          </div>
        </div>

        <div v-else key="welcome-preview" class="py-4">
          <div class="preview-welcome-icon mx-auto mb-3 d-flex align-center justify-center">
            <v-icon icon="mdi-heart-multiple-outline" size="40" color="#FFE89E" />
          </div>
          <div
            class="text-h5 text-white mb-2 preview-shadow"
            :class="isKhmer ? 'font-khmer-moul' : 'font-serif-wedding font-weight-bold'"
            style="line-height: 1.55"
          >
            {{ displayMode === 'WELCOME' ? t('display.waitingPrimary') : t('preview.waitingTitle') }}
          </div>
          <div class="text-body-2" :class="{ 'font-khmer-moul': !isKhmer }" style="color: #FFE89E">
            {{ displayMode === 'WELCOME' ? t('display.waitingSecondary') : t('preview.waitingSubtitle') }}
          </div>
        </div>
      </Transition>
    </div>

    <div class="text-center mt-4 pt-3" style="border-top: 1px solid rgba(255, 255, 255, 0.28)">
      <span class="text-caption font-khmer-moul text-white" style="line-height: 1.6">
        {{ t('preview.blessing') }}
      </span>
    </div>
  </v-card>
</template>

<script setup lang="ts">
import {
  formatDateTime,
  formatGiftAmount,
  type DisplayMode,
  type LatestWeddingGift,
} from '~/types/wedding'

const props = withDefaults(
  defineProps<{
    gift: LatestWeddingGift | null
    displayMode?: DisplayMode
    togglingMode?: boolean
    version?: number
  }>(),
  {
    displayMode: 'LATEST_GUEST',
    togglingMode: false,
  }
)

defineEmits<{
  'toggle-display-mode': [nextMode: DisplayMode]
}>()

const { t, isKhmer } = useI18n()

const transitionKey = computed(() =>
  props.displayMode === 'LATEST_GUEST' && props.gift
    ? `${props.gift.id}-${props.gift.name}-${props.gift.amount}-${props.gift.currency}-${props.gift.guestFrom}-${props.gift.guestType}-${props.version ?? 0}`
    : 'welcome'
)
</script>

<style scoped>
.preview-card {
  background: linear-gradient(155deg, #064219 0%, #095922 55%, #042E11 100%) !important;
  border: 1.5px solid rgba(255, 232, 158, 0.45);
  box-shadow: 0 12px 32px rgba(3, 36, 14, 0.3) !important;
}

.preview-inner {
  border-radius: 16px;
  background-color: #053D17;
  background-image: url('/images/display-bg-kbach-khmer.svg');
  background-size: 100% 100%;
  background-position: center;
  background-repeat: no-repeat;
  border: 1px solid rgba(255, 232, 158, 0.5);
}

.preview-couple-pill {
  padding: 6px 20px;
  border-radius: 999px;
  background: rgba(3, 42, 16, 0.58);
  backdrop-filter: blur(6px);
  border: 1px solid rgba(255, 232, 158, 0.78);
}

.white-divider {
  width: 72px;
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(255, 232, 158, 0.9), transparent);
}

.amount-pill {
  background: rgba(2, 36, 13, 0.68);
  backdrop-filter: blur(6px);
  border: 1.5px solid rgba(255, 232, 158, 0.88);
  border-radius: 14px;
}

.preview-welcome-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  background: rgba(3, 42, 16, 0.56);
  border: 1.5px solid rgba(255, 232, 158, 0.82);
}

.preview-shadow {
  text-shadow: 0 3px 12px rgba(2, 26, 10, 0.55);
}

.preview-guest-name {
  font-family: 'Plus Jakarta Sans', 'Khmer OS Muol Light', 'Khmer OS Muol', 'Moul', 'Noto Sans Khmer', sans-serif;
  line-height: 1.45;
}

.text-teal-dark {
  color: #053614 !important;
}

.break-word {
  word-break: break-word;
}
</style>
