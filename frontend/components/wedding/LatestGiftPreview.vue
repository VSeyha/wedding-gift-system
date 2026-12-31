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
          <div class="text-body-2 mb-2 preview-welcome-label" :class="isKhmer ? 'font-khmer-moul' : 'font-serif-wedding'">
            {{ t('preview.welcome') }}
          </div>

          <div class="olive-divider mx-auto mb-3" />

          <div class="text-h4 font-weight-bold mb-3 break-word preview-guest-name">
            {{ gift.name }}
          </div>

          <div class="amount-pill d-inline-block px-6 py-2 mb-3">
            <span class="text-h3 font-weight-bold" style="color: #FFE89E">
              {{ formatGiftAmount(gift.amount, gift.currency) }}
            </span>
          </div>

          <div class="d-flex align-center justify-center ga-2 text-body-1 mb-3 preview-location">
            <v-icon icon="mdi-map-marker" size="18" color="#8A6112" />
            <span>{{ gift.guestFrom }}</span>
          </div>

          <div class="mb-3">
            <v-chip
              size="default"
              variant="flat"
              :color="gift.guestType === 'GROOM' ? '#1E4D6B' : '#9C3658'"
              class="text-white font-weight-bold px-4"
              style="border: 1px solid rgba(255, 255, 255, 0.65)"
            >
              {{ gift.guestType === 'GROOM' ? t('display.groomBadgePrimary') : t('display.brideBadgePrimary') }}
              <span class="ml-2 font-weight-regular" style="opacity: 0.9">
                ({{ gift.guestType === 'GROOM' ? t('display.groomBadgeSecondary') : t('display.brideBadgeSecondary') }})
              </span>
            </v-chip>
          </div>

          <div class="text-caption preview-timestamp">
            <v-icon icon="mdi-clock-outline" size="14" class="mr-1" />
            {{ formatDateTime(gift.createdAt) }}
          </div>
        </div>

        <div v-else key="welcome-preview" class="py-4">
          <div class="preview-welcome-icon mx-auto mb-3 d-flex align-center justify-center">
            <v-icon icon="mdi-heart-multiple-outline" size="40" color="#FFE89E" />
          </div>
          <div
            class="text-h5 mb-2 preview-welcome-title"
            :class="isKhmer ? 'font-khmer-moul' : 'font-serif-wedding font-weight-bold'"
            style="line-height: 1.55"
          >
            {{ displayMode === 'WELCOME' ? t('display.waitingPrimary') : t('preview.waitingTitle') }}
          </div>
          <div class="text-body-2 font-weight-semibold preview-welcome-sub" :class="{ 'font-khmer-moul': !isKhmer }">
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
  background: linear-gradient(155deg, #253E17 0%, #3B5E28 55%, #1E3312 100%) !important;
  border: 1.5px solid rgba(200, 157, 60, 0.55);
  box-shadow: 0 12px 32px rgba(24, 43, 14, 0.24) !important;
}

.preview-inner {
  border-radius: 16px;
  background-color: #F2F3D7;
  background-image: url('/images/bg-background.jpg');
  background-size: 100% 100%;
  background-position: center;
  background-repeat: no-repeat;
  border: 1.5px solid rgba(200, 157, 60, 0.55);
}

.preview-couple-pill {
  padding: 6px 20px;
  border-radius: 999px;
  background: linear-gradient(135deg, rgba(37, 62, 23, 0.94) 0%, rgba(59, 94, 40, 0.94) 100%);
  border: 1.5px solid #C89D3C;
  box-shadow: 0 6px 16px rgba(37, 62, 23, 0.22);
}

.preview-welcome-label {
  color: #355521;
  line-height: 1.55;
  text-shadow: 0 1px 6px rgba(242, 243, 215, 0.95);
}

.olive-divider {
  width: 84px;
  height: 2px;
  background: linear-gradient(90deg, transparent, #8A9A5B, #C89D3C, #8A9A5B, transparent);
}

.amount-pill {
  background: linear-gradient(135deg, #253E17 0%, #3B5E28 100%);
  border: 1.5px solid #C89D3C;
  border-radius: 14px;
  box-shadow: 0 8px 20px rgba(37, 62, 23, 0.24);
}

.preview-welcome-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  background: linear-gradient(135deg, #253E17 0%, #3B5E28 100%);
  border: 2px solid #C89D3C;
  box-shadow: 0 8px 20px rgba(37, 62, 23, 0.22);
}

.preview-welcome-title {
  color: #1F3913;
  text-shadow: 0 1px 8px rgba(242, 243, 215, 0.95);
}

.preview-welcome-sub {
  color: #7D5B14;
  text-shadow: 0 1px 6px rgba(242, 243, 215, 0.95);
}

.preview-guest-name {
  font-family: 'Plus Jakarta Sans', 'Khmer OS Muol Light', 'Khmer OS Muol', 'Moul', 'Noto Sans Khmer', sans-serif;
  color: #1C3410;
  line-height: 1.45;
  text-shadow: 0 2px 10px rgba(242, 243, 215, 0.95);
}

.preview-location {
  color: #2A481A;
  font-weight: 600;
  text-shadow: 0 1px 6px rgba(242, 243, 215, 0.95);
}

.preview-timestamp {
  color: #4D643D;
  font-weight: 500;
}

.text-teal-dark {
  color: #1E3312 !important;
}

.break-word {
  word-break: break-word;
}
</style>
