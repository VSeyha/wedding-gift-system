<template>
  <v-table hover class="wedding-table">
    <thead>
      <tr>
        <th class="text-center" style="width: 64px">{{ t('table.no') }}</th>
        <th>{{ t('table.guestName') }}</th>
        <th>{{ t('table.guestFrom') }}</th>
        <th class="text-center">{{ t('table.guestType') }}</th>
        <th class="text-center">{{ t('table.payment') }}</th>
        <th class="text-center">{{ t('table.currency') }}</th>
        <th class="text-right">{{ t('table.amount') }}</th>
        <th>{{ t('table.createdAt') }}</th>
        <th v-if="showActions" class="text-center" style="width: 192px">{{ t('table.actions') }}</th>
      </tr>
    </thead>
    <tbody>
      <tr v-if="loading">
        <td :colspan="showActions ? 9 : 8" class="text-center py-8">
          <v-progress-circular indeterminate color="primary" size="28" />
          <div class="text-caption text-medium-emphasis mt-2">{{ t('table.loading') }}</div>
        </td>
      </tr>

      <tr v-else-if="items.length === 0">
        <td :colspan="showActions ? 9 : 8" class="text-center py-8 text-medium-emphasis">
          <v-icon icon="mdi-inbox-outline" size="36" class="mb-2" />
          <div>{{ t('table.empty') }}</div>
        </td>
      </tr>

      <tr v-for="(item, index) in items" v-else :key="item.id">
        <td class="text-center text-medium-emphasis font-weight-medium">
          {{ startIndex + index + 1 }}
        </td>
        <td class="font-weight-semibold text-primary">
          {{ item.name }}
        </td>
        <td>{{ item.guestFrom }}</td>
        <td class="text-center">
          <v-chip
            size="small"
            variant="tonal"
            :color="item.guestType === 'GROOM' ? '#2B5F82' : '#9E2A52'"
            class="font-weight-semibold"
          >
            {{ item.guestType === 'GROOM' ? t('form.groom') : t('form.bride') }}
          </v-chip>
        </td>
        <td class="text-center">
          <v-chip
            size="small"
            variant="tonal"
            :color="item.paymentMethod === 'QR' ? 'info' : 'success'"
            class="font-weight-semibold"
          >
            <v-icon :icon="item.paymentMethod === 'QR' ? 'mdi-qrcode' : 'mdi-cash'" start size="14" />
            {{ item.paymentMethod === 'QR' ? t('form.qr') : t('form.cash') }}
          </v-chip>
        </td>
        <td class="text-center">
          <v-chip
            size="small"
            variant="outlined"
            :color="item.currency === 'USD' ? 'success' : 'secondary'"
            class="font-weight-bold"
          >
            {{ item.currency }}
          </v-chip>
        </td>
        <td
          class="text-right font-weight-bold"
          :class="item.currency === 'USD' ? 'text-success' : 'khr-amount-text'"
        >
          {{ formatGiftAmount(item.amount, item.currency) }}
        </td>
        <td class="text-body-2 text-medium-emphasis">
          {{ formatDateTime(item.createdAt) }}
        </td>
        <td v-if="showActions" class="text-center">
          <div class="d-inline-flex align-center ga-1">
            <v-tooltip :text="t('table.displayTooltip')" location="top">
              <template #activator="{ props: tip }">
                <v-btn
                  v-bind="tip"
                  icon="mdi-monitor-eye"
                  size="small"
                  :variant="activeDisplayGiftId === item.id ? 'tonal' : 'text'"
                  color="success"
                  :loading="displayingId === item.id"
                  :disabled="displayingId !== null && displayingId !== item.id"
                  :aria-label="t('table.displayTooltip')"
                  @click="$emit('display', item)"
                />
              </template>
            </v-tooltip>

            <v-tooltip :text="t('table.viewTooltip')" location="top">
              <template #activator="{ props: tip }">
                <v-btn
                  v-bind="tip"
                  icon="mdi-eye-outline"
                  size="small"
                  variant="text"
                  color="info"
                  :to="`/admin/gifts/${item.id}`"
                />
              </template>
            </v-tooltip>

            <v-tooltip :text="t('table.editTooltip')" location="top">
              <template #activator="{ props: tip }">
                <v-btn
                  v-bind="tip"
                  icon="mdi-pencil-outline"
                  size="small"
                  variant="text"
                  color="primary"
                  @click="$emit('edit', item)"
                />
              </template>
            </v-tooltip>

            <v-tooltip :text="t('table.deleteTooltip')" location="top">
              <template #activator="{ props: tip }">
                <v-btn
                  v-bind="tip"
                  icon="mdi-trash-can-outline"
                  size="small"
                  variant="text"
                  color="error"
                  @click="$emit('delete', item)"
                />
              </template>
            </v-tooltip>
          </div>
        </td>
      </tr>
    </tbody>
  </v-table>
</template>

<script setup lang="ts">
import { formatDateTime, formatGiftAmount, type WeddingGift } from '~/types/wedding'

withDefaults(
  defineProps<{
    items: WeddingGift[]
    loading?: boolean
    startIndex?: number
    showActions?: boolean
    displayingId?: number | null
    activeDisplayGiftId?: number | null
  }>(),
  {
    loading: false,
    startIndex: 0,
    showActions: true,
    displayingId: null,
    activeDisplayGiftId: null,
  }
)

defineEmits<{
  display: [gift: WeddingGift]
  edit: [gift: WeddingGift]
  delete: [gift: WeddingGift]
}>()

const { t } = useI18n()
</script>

<style scoped>
.wedding-table thead th {
  background-color: #EEF2E4 !important;
  color: #253E17 !important;
  font-weight: 700 !important;
  font-size: 0.78rem !important;
  letter-spacing: 0.3px;
  white-space: nowrap;
}

.khr-amount-text {
  color: #8A6112;
}
</style>
