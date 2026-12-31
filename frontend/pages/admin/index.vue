<template>
  <div class="admin-layout">
    <WeddingAdminHeader />

    <v-main class="pb-10">
      <v-container fluid class="px-4 px-md-8 pt-6" style="max-width: 1480px">
        <!-- Dashboard Summary Cards -->
        <section class="mb-6">
          <WeddingDashboardCards
            :stats="giftStore.dashboardStats"
            :show-financial-totals="authStore.isAdmin"
          />
        </section>

        <!-- Split Workspace: Gift Registration Form + Live Latest Guest Preview -->
        <v-row class="mb-6">
          <v-col cols="12" lg="7">
            <WeddingGiftForm @saved="handleGiftSaved" />
          </v-col>
          <v-col cols="12" lg="5">
            <WeddingLatestGiftPreview
              :gift="giftStore.latestGift"
              :display-mode="giftStore.displayMode"
              :toggling-mode="togglingDisplayMode"
              :version="giftStore.latestGiftVersion"
              @toggle-display-mode="handleToggleDisplayMode"
            />
          </v-col>
        </v-row>

        <!-- Recent Registrations Table -->
        <v-card class="wedding-card overflow-hidden">
          <div class="d-flex flex-wrap align-center justify-space-between ga-3 pa-5 pb-4">
            <div>
              <h2 class="text-h6 font-weight-bold text-primary">{{ t('admin.recentTitle') }}</h2>
              <p class="text-caption text-medium-emphasis mb-0">
                {{ t('admin.recentSubtitle') }}
              </p>
            </div>
            <div class="d-flex align-center ga-2">
              <v-btn
                v-if="authStore.isAdmin"
                variant="tonal"
                color="primary"
                size="small"
                prepend-icon="mdi-microsoft-excel"
                :loading="exporting"
                class="text-none"
                @click="handleQuickExport"
              >
                {{ t('admin.exportExcel') }}
              </v-btn>
              <v-btn
                to="/admin/gifts"
                color="primary"
                size="small"
                append-icon="mdi-arrow-right"
                class="text-none"
              >
                {{ t('admin.viewAllGifts') }}
              </v-btn>
            </div>
          </div>

          <v-divider />

          <WeddingGiftTable
            :items="giftStore.recentGifts"
            :loading="loadingRecent"
            :displaying-id="displayingGiftId"
            :active-display-gift-id="activeDisplayGiftId"
            @display="handleShowOnDisplay"
            @edit="openEdit"
            @delete="openDelete"
          />
        </v-card>
      </v-container>
    </v-main>

    <WeddingGiftEditDialog
      v-model="editDialogOpen"
      :gift="selectedGift"
      @updated="handleRecordChanged(t('admin.updatedToast'))"
    />

    <WeddingGiftDeleteDialog
      v-model="deleteDialogOpen"
      :gift="selectedGift"
      @deleted="handleRecordChanged(t('admin.deletedToast'))"
    />

    <v-snackbar v-model="snackbar.show" :color="snackbar.color" timeout="3200" location="bottom right">
      <v-icon :icon="snackbar.icon" start size="18" />
      {{ snackbar.text }}
    </v-snackbar>
  </div>
</template>

<script setup lang="ts">
import { formatGiftAmount, type DisplayMode, type WeddingGift } from '~/types/wedding'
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
const { fetchDashboard, fetchRecentGifts, fetchLatestGift, fetchDisplayMode, updateDisplayMode, showGiftOnDisplay, exportExcel } = useWeddingGift()

const loadingRecent = ref(false)
const exporting = ref(false)
const togglingDisplayMode = ref(false)
const displayingGiftId = ref<number | null>(null)
const editDialogOpen = ref(false)
const deleteDialogOpen = ref(false)
const selectedGift = ref<WeddingGift | null>(null)

const activeDisplayGiftId = computed(() =>
  giftStore.displayMode === 'LATEST_GUEST' ? (giftStore.latestGift?.id ?? null) : null
)

const snackbar = reactive({
  show: false,
  text: '',
  color: 'success',
  icon: 'mdi-check-circle-outline',
})

function notify(text: string, color = 'success', icon = 'mdi-check-circle-outline') {
  snackbar.text = text
  snackbar.color = color
  snackbar.icon = icon
  snackbar.show = true
}

async function refreshAdminData() {
  loadingRecent.value = true
  try {
    await Promise.all([fetchDashboard(), fetchRecentGifts(10), fetchLatestGift(), fetchDisplayMode()])
  } finally {
    loadingRecent.value = false
  }
}

async function handleToggleDisplayMode(nextMode: DisplayMode) {
  togglingDisplayMode.value = true
  try {
    const mode = await updateDisplayMode(nextMode)
    notify(mode === 'WELCOME' ? t('preview.welcomeSwitchedToast') : t('preview.latestSwitchedToast'))
  } catch (err: any) {
    notify(err?.message || 'Failed to update display mode', 'error', 'mdi-alert-circle-outline')
  } finally {
    togglingDisplayMode.value = false
  }
}

async function handleShowOnDisplay(gift: WeddingGift) {
  displayingGiftId.value = gift.id
  try {
    await showGiftOnDisplay(gift.id)
    notify(t('admin.displayedToast', { name: gift.name }), 'success', 'mdi-monitor-eye')
  } catch (err: any) {
    notify(err?.message || t('admin.displayFailedToast'), 'error', 'mdi-alert-circle-outline')
  } finally {
    displayingGiftId.value = null
  }
}

useWeddingWebSocket({
  onEvent: () => {
    fetchDashboard().catch(() => {})
    fetchRecentGifts(10).catch(() => {})
  },
})

async function handleGiftSaved(gift: WeddingGift) {
  notify(t('admin.savedToast', { name: gift.name, amount: formatGiftAmount(gift.amount, gift.currency) }))
  await Promise.all([fetchDashboard(), fetchRecentGifts(10)])
}

function openEdit(gift: WeddingGift) {
  selectedGift.value = gift
  editDialogOpen.value = true
}

function openDelete(gift: WeddingGift) {
  selectedGift.value = gift
  deleteDialogOpen.value = true
}

async function handleRecordChanged(message: string) {
  notify(message)
  await refreshAdminData()
}

async function handleQuickExport() {
  exporting.value = true
  try {
    await exportExcel()
    notify(t('admin.exportedToast'))
  } catch (err: any) {
    notify(err?.message || t('admin.exportFailedToast'), 'error', 'mdi-alert-circle-outline')
  } finally {
    exporting.value = false
  }
}

onMounted(() => {
  refreshAdminData()
})
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
  background-color: #F7F8F0;
}
</style>
