<template>
  <div class="admin-layout">
    <WeddingAdminHeader />

    <v-main class="pb-10">
      <v-container fluid class="px-4 px-md-8 pt-6" style="max-width: 1480px">
        <!-- Page Title & Report Presets -->
        <div class="d-flex flex-wrap align-center justify-space-between ga-3 mb-5">
          <div>
            <h1 class="text-h5 font-weight-bold text-primary">{{ t('gifts.title') }}</h1>
            <p class="text-caption text-medium-emphasis mb-0">
              {{ t('gifts.subtitle') }}
            </p>
          </div>
          <div class="d-flex flex-wrap align-center ga-2">
            <v-btn
              v-if="authStore.isAdmin"
              color="success"
              prepend-icon="mdi-microsoft-excel"
              :loading="exporting"
              class="text-none font-weight-bold"
              @click="handleExport"
            >
              {{ t('gifts.exportFiltered') }}
            </v-btn>
            <v-btn
              to="/admin"
              color="primary"
              variant="outlined"
              prepend-icon="mdi-plus"
              class="text-none"
            >
              {{ t('gifts.registerGift') }}
            </v-btn>
          </div>
        </div>

        <!-- Quick Report Tabs -->
        <div class="d-flex flex-wrap ga-2 mb-4">
          <v-chip
            v-for="preset in reportPresets"
            :key="preset.id"
            :color="activePreset === preset.id ? 'primary' : undefined"
            :variant="activePreset === preset.id ? 'flat' : 'outlined'"
            class="font-weight-semibold cursor-pointer"
            @click="applyPreset(preset.id)"
          >
            {{ preset.label }}
          </v-chip>
        </div>

        <!-- Search & Filter Bar -->
        <v-card class="wedding-card pa-4 mb-5">
          <v-row dense align="center">
            <v-col cols="12" sm="6" md="4">
              <v-text-field
                v-model="filters.search"
                :label="t('gifts.searchName')"
                prepend-inner-icon="mdi-magnify"
                clearable
                hide-details
                @keyup.enter="applyFilters"
              />
            </v-col>

            <v-col cols="12" sm="6" md="4">
              <v-text-field
                v-model="filters.guestFrom"
                :label="t('gifts.guestLocation')"
                prepend-inner-icon="mdi-map-marker-outline"
                clearable
                hide-details
                @keyup.enter="applyFilters"
              />
            </v-col>

            <v-col cols="6" sm="6" md="2">
              <v-select
                v-model="filters.guestType"
                :label="t('table.guestType')"
                :items="[
                  { title: t('gifts.allGuests'), value: null },
                  { title: t('form.groomGuest'), value: 'GROOM' },
                  { title: t('form.brideGuest'), value: 'BRIDE' },
                ]"
                hide-details
              />
            </v-col>

            <v-col cols="6" sm="6" md="2">
              <v-select
                v-model="filters.currency"
                :label="t('table.currency')"
                :items="[
                  { title: t('gifts.all'), value: null },
                  { title: 'USD', value: 'USD' },
                  { title: 'KHR', value: 'KHR' },
                ]"
                hide-details
              />
            </v-col>

            <v-col cols="12" sm="4" md="2" class="mt-md-1">
              <v-select
                v-model="filters.paymentMethod"
                :label="t('table.payment')"
                :items="[
                  { title: t('gifts.all'), value: null },
                  { title: t('form.cash'), value: 'CASH' },
                  { title: t('form.qr'), value: 'QR' },
                ]"
                hide-details
              />
            </v-col>

            <v-col cols="12" sm="4" md="3" class="mt-md-1">
              <v-text-field
                v-model="filters.dateFrom"
                :label="t('gifts.dateFrom')"
                type="date"
                hide-details
              />
            </v-col>

            <v-col cols="12" sm="4" md="3" class="mt-md-1">
              <v-text-field
                v-model="filters.dateTo"
                :label="t('gifts.dateTo')"
                type="date"
                hide-details
              />
            </v-col>

            <v-col cols="12" md="4" class="mt-2 mt-md-1 d-flex justify-end align-center ga-2">
              <v-btn variant="text" size="default" class="text-none" @click="clearFilters">
                {{ t('gifts.clearFilters') }}
              </v-btn>
              <v-btn
                color="primary"
                size="default"
                prepend-icon="mdi-filter-outline"
                class="text-none font-weight-semibold"
                @click="applyFilters"
              >
                {{ t('gifts.applyFilters') }}
              </v-btn>
            </v-col>
          </v-row>
        </v-card>

        <!-- Gift Records Table -->
        <v-card class="wedding-card overflow-hidden">
          <div class="d-flex align-center justify-space-between px-5 py-3" style="background-color: #EEF2E4">
            <span class="text-body-2 font-weight-semibold text-primary">
              {{ t('gifts.totalMatching') }} {{ giftStore.giftsPage.totalElements.toLocaleString() }}
            </span>
            <v-select
              v-model="pageSize"
              :items="[10, 20, 50, 100]"
              :label="t('gifts.perPage')"
              density="compact"
              variant="outlined"
              bg-color="white"
              hide-details
              style="max-width: 130px"
              @update:model-value="onPageSizeChange"
            />
          </div>

          <WeddingGiftTable
            :items="giftStore.giftsPage.items"
            :loading="loading"
            :start-index="currentPage * pageSize"
            :displaying-id="displayingGiftId"
            :active-display-gift-id="activeDisplayGiftId"
            @display="handleShowOnDisplay"
            @edit="openEdit"
            @delete="openDelete"
          />

          <div v-if="giftStore.giftsPage.totalPages > 1" class="d-flex justify-center py-4">
            <v-pagination
              v-model="uiPage"
              :length="giftStore.giftsPage.totalPages"
              :total-visible="7"
              color="primary"
              @update:model-value="onPageChange"
            />
          </div>
        </v-card>
      </v-container>
    </v-main>

    <WeddingGiftEditDialog
      v-model="editDialogOpen"
      :gift="selectedGift"
      @updated="onRecordMutated(t('admin.updatedToast'))"
    />

    <WeddingGiftDeleteDialog
      v-model="deleteDialogOpen"
      :gift="selectedGift"
      @deleted="onRecordMutated(t('admin.deletedToast'))"
    />

    <v-snackbar v-model="snackbar.show" :color="snackbar.color" timeout="3000" location="bottom right">
      {{ snackbar.text }}
    </v-snackbar>
  </div>
</template>

<script setup lang="ts">
import type { WeddingCurrency, WeddingGift, WeddingGuestType, WeddingPaymentMethod } from '~/types/wedding'
import { useAuthStore } from '~/stores/auth'
import { useWeddingGiftStore } from '~/stores/weddingGift'
import { useWeddingGift } from '~/composables/useWeddingGift'
import { useWeddingWebSocket } from '~/composables/useWeddingWebSocket'

definePageMeta({
  middleware: ['auth'],
})

const { t } = useI18n()
const authStore = useAuthStore()
const giftStore = useWeddingGiftStore()
const { listGifts, showGiftOnDisplay, exportExcel } = useWeddingGift()

useWeddingWebSocket()

const loading = ref(false)
const exporting = ref(false)
const displayingGiftId = ref<number | null>(null)
const currentPage = ref(0)
const uiPage = ref(1)
const pageSize = ref(20)
const activePreset = ref<'all' | 'groom' | 'bride' | 'usd' | 'khr' | 'cash' | 'qr'>('all')

const activeDisplayGiftId = computed(() =>
  giftStore.displayMode === 'LATEST_GUEST' ? (giftStore.latestGift?.id ?? null) : null
)

const filters = reactive<{
  search: string
  guestFrom: string
  guestType: WeddingGuestType | null
  currency: WeddingCurrency | null
  paymentMethod: WeddingPaymentMethod | null
  dateFrom: string
  dateTo: string
}>({
  search: '',
  guestFrom: '',
  guestType: null,
  currency: null,
  paymentMethod: null,
  dateFrom: '',
  dateTo: '',
})

const reportPresets = computed(() => [
  { id: 'all' as const, label: t('gifts.presetAll') },
  { id: 'groom' as const, label: t('gifts.presetGroom') },
  { id: 'bride' as const, label: t('gifts.presetBride') },
  { id: 'usd' as const, label: t('gifts.presetUsd') },
  { id: 'khr' as const, label: t('gifts.presetKhr') },
  { id: 'cash' as const, label: t('gifts.presetCash') },
  { id: 'qr' as const, label: t('gifts.presetQr') },
])

const editDialogOpen = ref(false)
const deleteDialogOpen = ref(false)
const selectedGift = ref<WeddingGift | null>(null)
const snackbar = reactive({ show: false, text: '', color: 'success' })

function notify(text: string, color = 'success') {
  snackbar.text = text
  snackbar.color = color
  snackbar.show = true
}

async function loadGifts() {
  loading.value = true
  try {
    await listGifts({
      search: filters.search || undefined,
      guestFrom: filters.guestFrom || undefined,
      guestType: filters.guestType,
      currency: filters.currency,
      paymentMethod: filters.paymentMethod,
      dateFrom: filters.dateFrom || undefined,
      dateTo: filters.dateTo || undefined,
      page: currentPage.value,
      size: pageSize.value,
    })
  } catch (err: any) {
    notify(err?.message || t('gifts.loadError'), 'error')
  } finally {
    loading.value = false
  }
}

function applyPreset(preset: 'all' | 'groom' | 'bride' | 'usd' | 'khr' | 'cash' | 'qr') {
  activePreset.value = preset
  filters.guestType = preset === 'groom' ? 'GROOM' : preset === 'bride' ? 'BRIDE' : null
  filters.currency = preset === 'usd' ? 'USD' : preset === 'khr' ? 'KHR' : null
  filters.paymentMethod = preset === 'cash' ? 'CASH' : preset === 'qr' ? 'QR' : null
  currentPage.value = 0
  uiPage.value = 1
  loadGifts()
}

function applyFilters() {
  currentPage.value = 0
  uiPage.value = 1
  loadGifts()
}

function clearFilters() {
  activePreset.value = 'all'
  filters.search = ''
  filters.guestFrom = ''
  filters.guestType = null
  filters.currency = null
  filters.paymentMethod = null
  filters.dateFrom = ''
  filters.dateTo = ''
  currentPage.value = 0
  uiPage.value = 1
  loadGifts()
}

function onPageChange(newUiPage: number) {
  currentPage.value = newUiPage - 1
  loadGifts()
}

function onPageSizeChange() {
  currentPage.value = 0
  uiPage.value = 1
  loadGifts()
}

async function handleShowOnDisplay(gift: WeddingGift) {
  displayingGiftId.value = gift.id
  try {
    await showGiftOnDisplay(gift.id)
    notify(t('admin.displayedToast', { name: gift.name }))
  } catch (err: any) {
    notify(err?.message || t('admin.displayFailedToast'), 'error')
  } finally {
    displayingGiftId.value = null
  }
}

function openEdit(gift: WeddingGift) {
  selectedGift.value = gift
  editDialogOpen.value = true
}

function openDelete(gift: WeddingGift) {
  selectedGift.value = gift
  deleteDialogOpen.value = true
}

async function onRecordMutated(msg: string) {
  notify(msg)
  await loadGifts()
}

async function handleExport() {
  exporting.value = true
  try {
    await exportExcel({
      search: filters.search || undefined,
      guestFrom: filters.guestFrom || undefined,
      guestType: filters.guestType,
      currency: filters.currency,
      paymentMethod: filters.paymentMethod,
      dateFrom: filters.dateFrom || undefined,
      dateTo: filters.dateTo || undefined,
    })
    notify(t('admin.exportedToast'))
  } catch (err: any) {
    notify(err?.message || t('admin.exportFailedToast'), 'error')
  } finally {
    exporting.value = false
  }
}

onMounted(() => {
  loadGifts()
})
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
  background-color: #F7F8F0;
}
</style>
