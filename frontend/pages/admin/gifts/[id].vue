<template>
  <div class="admin-layout">
    <WeddingAdminHeader />

    <v-main class="pb-10">
      <v-container style="max-width: 860px" class="pt-6 px-4">
        <div class="mb-4">
          <v-btn to="/admin/gifts" variant="text" color="primary" prepend-icon="mdi-arrow-left" class="text-none">
            {{ t('detail.backToRecords') }}
          </v-btn>
        </div>

        <v-card v-if="loading" class="wedding-card pa-10 text-center">
          <v-progress-circular indeterminate color="primary" />
          <div class="text-body-2 text-medium-emphasis mt-3">{{ t('detail.loading') }}</div>
        </v-card>

        <v-alert v-else-if="errorMsg" type="error" variant="tonal" class="mb-4">
          {{ errorMsg }}
        </v-alert>

        <v-card v-else-if="gift" class="wedding-card overflow-hidden">
          <div class="detail-banner pa-6 text-white d-flex flex-wrap align-center justify-space-between ga-3">
            <div>
              <div class="text-overline" style="color: #E8CF87">{{ t('detail.recordHeader', { id: gift.id }) }}</div>
              <h1 class="text-h4 font-weight-bold">{{ gift.name }}</h1>
            </div>
            <div class="text-h4 font-weight-bold" style="color: #E8CF87">
              {{ formatGiftAmount(gift.amount, gift.currency) }}
            </div>
          </div>

          <div class="pa-6">
            <v-row>
              <v-col cols="12" sm="6">
                <div class="text-caption text-medium-emphasis font-weight-semibold">{{ t('detail.guestLocation') }}</div>
                <div class="text-body-1 font-weight-semibold mt-1">{{ gift.guestFrom }}</div>
              </v-col>

              <v-col cols="12" sm="6">
                <div class="text-caption text-medium-emphasis font-weight-semibold">{{ t('detail.guestType') }}</div>
                <div class="mt-1">
                  <v-chip
                    size="small"
                    :color="gift.guestType === 'GROOM' ? '#2B5F82' : '#9E2A52'"
                    variant="tonal"
                    class="font-weight-semibold"
                  >
                    {{ gift.guestType === 'GROOM' ? t('form.groomGuest') : t('form.brideGuest') }}
                  </v-chip>
                </div>
              </v-col>

              <v-col cols="12" sm="6">
                <div class="text-caption text-medium-emphasis font-weight-semibold">{{ t('detail.currency') }}</div>
                <div class="text-body-1 font-weight-semibold mt-1">{{ gift.currency }}</div>
              </v-col>

              <v-col cols="12" sm="6">
                <div class="text-caption text-medium-emphasis font-weight-semibold">{{ t('detail.paymentMethod') }}</div>
                <div class="mt-1">
                  <v-chip
                    size="small"
                    :color="gift.paymentMethod === 'QR' ? 'info' : 'success'"
                    variant="tonal"
                    class="font-weight-semibold"
                  >
                    <v-icon :icon="gift.paymentMethod === 'QR' ? 'mdi-qrcode' : 'mdi-cash'" start size="15" />
                    {{ gift.paymentMethod === 'QR' ? t('form.qr') : t('form.cash') }}
                  </v-chip>
                </div>
              </v-col>

              <v-col cols="12">
                <div class="text-caption text-medium-emphasis font-weight-semibold">{{ t('detail.requestUuid') }}</div>
                <div class="text-body-2 font-weight-medium mt-1" style="font-family: monospace">
                  {{ gift.clientRequestId }}
                </div>
              </v-col>

              <v-col cols="12"><v-divider /></v-col>

              <v-col cols="12" sm="6">
                <div class="text-caption text-medium-emphasis font-weight-semibold">{{ t('detail.createdAt') }}</div>
                <div class="text-body-2 font-weight-medium mt-1">{{ formatDateTime(gift.createdAt) }}</div>
              </v-col>

              <v-col cols="12" sm="6">
                <div class="text-caption text-medium-emphasis font-weight-semibold">{{ t('detail.updatedAt') }}</div>
                <div class="text-body-2 font-weight-medium mt-1">{{ formatDateTime(gift.updatedAt) }}</div>
              </v-col>
            </v-row>

            <div class="d-flex flex-wrap justify-end ga-3 mt-6 pt-4" style="border-top: 1px solid rgba(0, 0, 0, 0.08)">
              <v-btn
                color="success"
                variant="flat"
                prepend-icon="mdi-monitor-eye"
                :loading="displaying"
                class="text-none font-weight-semibold"
                @click="handleShowOnDisplay"
              >
                {{ t('detail.showOnDisplay') }}
              </v-btn>
              <v-btn
                color="primary"
                variant="outlined"
                prepend-icon="mdi-pencil-outline"
                class="text-none"
                @click="editOpen = true"
              >
                {{ t('detail.editGift') }}
              </v-btn>
              <v-btn
                color="error"
                variant="tonal"
                prepend-icon="mdi-trash-can-outline"
                class="text-none"
                @click="deleteOpen = true"
              >
                {{ t('detail.deleteGift') }}
              </v-btn>
            </div>
          </div>
        </v-card>
      </v-container>
    </v-main>

    <WeddingGiftEditDialog
      v-model="editOpen"
      :gift="gift"
      @updated="onUpdated"
    />

    <WeddingGiftDeleteDialog
      v-model="deleteOpen"
      :gift="gift"
      @deleted="onDeleted"
    />

    <v-snackbar v-model="snackbar.show" :color="snackbar.color" timeout="3000" location="bottom right">
      {{ snackbar.text }}
    </v-snackbar>
  </div>
</template>

<script setup lang="ts">
import {
  formatDateTime,
  formatGiftAmount,
  type WeddingGift,
} from '~/types/wedding'
import { useWeddingGift } from '~/composables/useWeddingGift'
import { useWeddingWebSocket } from '~/composables/useWeddingWebSocket'

definePageMeta({
  middleware: ['auth'],
})

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const { getGiftById, showGiftOnDisplay } = useWeddingGift()

useWeddingWebSocket()

const gift = ref<WeddingGift | null>(null)
const loading = ref(true)
const displaying = ref(false)
const errorMsg = ref('')
const editOpen = ref(false)
const deleteOpen = ref(false)
const snackbar = reactive({ show: false, text: '', color: 'success' })

async function handleShowOnDisplay() {
  if (!gift.value) return
  displaying.value = true
  try {
    await showGiftOnDisplay(gift.value.id)
    snackbar.text = t('admin.displayedToast', { name: gift.value.name })
    snackbar.color = 'success'
    snackbar.show = true
  } catch (err: any) {
    snackbar.text = err?.message || t('admin.displayFailedToast')
    snackbar.color = 'error'
    snackbar.show = true
  } finally {
    displaying.value = false
  }
}

async function loadDetail() {
  loading.value = true
  errorMsg.value = ''
  try {
    gift.value = await getGiftById(String(route.params.id))
  } catch (err: any) {
    errorMsg.value = err?.message || t('detail.notFound')
  } finally {
    loading.value = false
  }
}

function onUpdated(updated: WeddingGift) {
  gift.value = updated
}

function onDeleted() {
  router.push('/admin/gifts')
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
  background-color: #F7F8F0;
}

.detail-banner {
  background: linear-gradient(135deg, #253E17 0%, #3B5E28 100%);
  border-bottom: 2px solid #C89D3C;
}
</style>
