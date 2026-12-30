<template>
  <v-dialog :model-value="modelValue" max-width="460" persistent @update:model-value="$emit('update:modelValue', $event)">
    <v-card class="pa-5">
      <div class="d-flex align-center ga-3 mb-3">
        <v-avatar color="#FDECEA" size="42">
          <v-icon icon="mdi-alert-outline" color="error" size="24" />
        </v-avatar>
        <div>
          <h3 class="text-h6 font-weight-bold text-error">{{ t('deleteDialog.title') }}</h3>
          <p class="text-caption text-medium-emphasis mb-0">
            {{ t('deleteDialog.subtitle') }}
          </p>
        </div>
      </div>

      <v-sheet v-if="gift" rounded="lg" color="#FAF6F0" class="pa-3 mb-4 wedding-gold-border">
        <div class="text-subtitle-1 font-weight-bold text-primary">{{ gift.name }}</div>
        <div class="text-body-2 mt-1">
          {{ t('deleteDialog.amountLabel') }}
          <strong>{{ formatGiftAmount(gift.amount, gift.currency) }}</strong> ·
          {{ gift.guestFrom }} ({{ gift.guestType === 'GROOM' ? t('form.groom') : t('form.bride') }})
        </div>
      </v-sheet>

      <p class="text-body-2 text-medium-emphasis mb-4">
        {{ t('deleteDialog.body') }}
      </p>

      <v-alert v-if="errorMsg" type="error" variant="tonal" density="compact" class="mb-3">
        {{ errorMsg }}
      </v-alert>

      <div class="d-flex justify-end ga-2">
        <v-btn variant="text" class="text-none" :disabled="deleting" @click="$emit('update:modelValue', false)">
          {{ t('deleteDialog.cancel') }}
        </v-btn>
        <v-btn color="error" class="text-none" :loading="deleting" prepend-icon="mdi-trash-can-outline" @click="confirmDelete">
          {{ t('deleteDialog.confirm') }}
        </v-btn>
      </div>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { formatGiftAmount, type WeddingGift } from '~/types/wedding'
import { useWeddingGift } from '~/composables/useWeddingGift'

const props = defineProps<{
  modelValue: boolean
  gift: WeddingGift | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  deleted: [id: number]
}>()

const { t } = useI18n()
const { deleteGift } = useWeddingGift()
const deleting = ref(false)
const errorMsg = ref('')

async function confirmDelete() {
  if (!props.gift || deleting.value) return
  deleting.value = true
  errorMsg.value = ''
  try {
    await deleteGift(props.gift.id)
    emit('deleted', props.gift.id)
    emit('update:modelValue', false)
  } catch (err: any) {
    errorMsg.value = err?.message || t('deleteDialog.failed')
  } finally {
    deleting.value = false
  }
}
</script>
