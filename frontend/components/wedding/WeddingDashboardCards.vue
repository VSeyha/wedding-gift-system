<template>
  <v-row dense>
    <v-col :cols="6" :sm="showTotals ? 4 : 6" :lg="showTotals ? 2 : 3">
      <v-card class="wedding-card pa-4 h-100">
        <div class="d-flex align-center justify-space-between mb-2">
          <span class="text-caption font-weight-semibold text-medium-emphasis">{{ t('dashboard.totalGifts') }}</span>
          <v-avatar size="32" color="#EEF2E4">
            <v-icon icon="mdi-gift-outline" size="18" color="primary" />
          </v-avatar>
        </div>
        <div class="text-h5 font-weight-bold text-primary">{{ stats.totalGifts.toLocaleString() }}</div>
        <div class="text-caption text-medium-emphasis mt-1">
          {{ t('dashboard.cashLabel') }}: {{ stats.cashGifts }} · {{ t('dashboard.qrLabel') }}: {{ stats.qrGifts }}
        </div>
      </v-card>
    </v-col>

    <v-col :cols="6" :sm="showTotals ? 4 : 6" :lg="showTotals ? 2 : 3">
      <v-card class="wedding-card pa-4 h-100">
        <div class="d-flex align-center justify-space-between mb-2">
          <span class="text-caption font-weight-semibold text-medium-emphasis">{{ t('dashboard.groomGuests') }}</span>
          <v-avatar size="32" color="#E8EEF5">
            <v-icon icon="mdi-account-tie" size="18" color="#2B5F82" />
          </v-avatar>
        </div>
        <div class="text-h5 font-weight-bold" style="color: #2B5F82">{{ stats.groomGuests.toLocaleString() }}</div>
        <div class="text-caption text-medium-emphasis mt-1">{{ t('dashboard.groomSub') }}</div>
      </v-card>
    </v-col>

    <v-col :cols="6" :sm="showTotals ? 4 : 6" :lg="showTotals ? 2 : 3">
      <v-card class="wedding-card pa-4 h-100">
        <div class="d-flex align-center justify-space-between mb-2">
          <span class="text-caption font-weight-semibold text-medium-emphasis">{{ t('dashboard.brideGuests') }}</span>
          <v-avatar size="32" color="#F8E8EE">
            <v-icon icon="mdi-flower-tulip-outline" size="18" color="#9E2A52" />
          </v-avatar>
        </div>
        <div class="text-h5 font-weight-bold" style="color: #9E2A52">{{ stats.brideGuests.toLocaleString() }}</div>
        <div class="text-caption text-medium-emphasis mt-1">{{ t('dashboard.brideSub') }}</div>
      </v-card>
    </v-col>

    <v-col v-if="showTotals" cols="6" sm="4" lg="2">
      <v-card class="wedding-card pa-4 h-100 usd-card">
        <div class="d-flex align-center justify-space-between mb-2">
          <span class="text-caption font-weight-semibold text-medium-emphasis">{{ t('dashboard.totalUsd') }}</span>
          <v-avatar size="32" color="#E5F2E9">
            <v-icon icon="mdi-currency-usd" size="18" color="success" />
          </v-avatar>
        </div>
        <div class="text-h5 font-weight-bold text-success">{{ formatGiftAmount(stats.totalUsd, 'USD') }}</div>
        <div class="text-caption text-medium-emphasis mt-1">
          {{ t('dashboard.groomShort') }}: {{ formatGiftAmount(stats.groomTotalUsd, 'USD') }} ·
          {{ t('dashboard.brideShort') }}: {{ formatGiftAmount(stats.brideTotalUsd, 'USD') }}
        </div>
      </v-card>
    </v-col>

    <v-col v-if="showTotals" cols="6" sm="4" lg="2">
      <v-card class="wedding-card pa-4 h-100 khr-card">
        <div class="d-flex align-center justify-space-between mb-2">
          <span class="text-caption font-weight-semibold text-medium-emphasis">{{ t('dashboard.totalKhr') }}</span>
          <v-avatar size="32" color="#FBF3E0">
            <v-icon icon="mdi-cash-multiple" size="18" color="#9C7118" />
          </v-avatar>
        </div>
        <div class="text-h5 font-weight-bold" style="color: #8A6112">{{ formatGiftAmount(stats.totalKhr, 'KHR') }}</div>
        <div class="text-caption text-medium-emphasis mt-1">
          {{ t('dashboard.groomShort') }}: {{ formatGiftAmount(stats.groomTotalKhr, 'KHR') }} ·
          {{ t('dashboard.brideShort') }}: {{ formatGiftAmount(stats.brideTotalKhr, 'KHR') }}
        </div>
      </v-card>
    </v-col>

    <v-col :cols="6" :sm="showTotals ? 4 : 6" :lg="showTotals ? 2 : 3">
      <v-card class="wedding-card pa-4 h-100">
        <div class="d-flex align-center justify-space-between mb-2">
          <span class="text-caption font-weight-semibold text-medium-emphasis">{{ t('dashboard.todayGifts') }}</span>
          <v-avatar size="32" color="#EEF2E4">
            <v-icon icon="mdi-calendar-today-outline" size="18" color="primary" />
          </v-avatar>
        </div>
        <div class="text-h5 font-weight-bold text-primary">{{ stats.todayGifts.toLocaleString() }}</div>
        <div class="text-caption text-medium-emphasis mt-1">{{ t('dashboard.registeredToday') }}</div>
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import { formatGiftAmount, type DashboardStats } from '~/types/wedding'

const props = withDefaults(
  defineProps<{
    stats: DashboardStats
    showFinancialTotals?: boolean
  }>(),
  {
    showFinancialTotals: false,
  }
)

const { t } = useI18n()

const showTotals = computed(
  () =>
    props.showFinancialTotals &&
    props.stats.canViewFinancialTotals !== false &&
    props.stats.totalUsd !== null &&
    props.stats.totalKhr !== null
)
</script>

<style scoped>
.usd-card {
  border-top: 3px solid #2E6F40;
}

.khr-card {
  border-top: 3px solid #C89D3C;
}
</style>
