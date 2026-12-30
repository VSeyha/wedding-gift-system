<template>
  <v-dialog :model-value="modelValue" max-width="580" persistent @update:model-value="$emit('update:modelValue', $event)">
    <v-card class="pa-5">
      <div class="d-flex align-center justify-space-between mb-4">
        <div>
          <h3 class="text-h6 font-weight-bold text-primary">{{ t('editDialog.title') }}</h3>
          <p class="text-caption text-medium-emphasis mb-0">
            {{ t('editDialog.subtitle', { id: gift?.id ?? '' }) }}
          </p>
        </div>
        <v-btn icon="mdi-close" variant="text" size="small" :disabled="saving" @click="close" />
      </div>

      <v-alert v-if="errorMsg" type="error" variant="tonal" density="compact" class="mb-4">
        {{ errorMsg }}
      </v-alert>

      <form @submit.prevent="onSubmit" novalidate>
        <v-row dense>
          <v-col cols="12">
            <v-text-field
              v-model="name"
              :label="t('form.guestName')"
              :error-messages="errors.name"
              :disabled="saving"
            />
          </v-col>

          <v-col cols="12" sm="4">
            <v-select
              v-model="guestType"
              :label="t('form.guestType')"
              :items="[
                { title: t('form.groomGuest'), value: 'GROOM' },
                { title: t('form.brideGuest'), value: 'BRIDE' },
              ]"
              :error-messages="errors.guestType"
              :disabled="saving"
            />
          </v-col>

          <v-col cols="12" sm="4">
            <v-select
              v-model="currency"
              :label="t('form.currency')"
              :items="[
                { title: 'USD ($)', value: 'USD' },
                { title: 'KHR (៛)', value: 'KHR' },
              ]"
              :error-messages="errors.currency"
              :disabled="saving"
            />
          </v-col>

          <v-col cols="12" sm="4">
            <v-select
              v-model="paymentMethod"
              :label="t('form.paymentMethod')"
              :items="[
                { title: t('form.cash'), value: 'CASH' },
                { title: t('form.qr'), value: 'QR' },
              ]"
              :error-messages="errors.paymentMethod"
              :disabled="saving"
            />
          </v-col>

          <v-col cols="12">
            <v-text-field
              v-model="amount"
              :label="t('editDialog.amount')"
              :prefix="currency === 'USD' ? '$' : '៛'"
              type="number"
              :step="currency === 'USD' ? '0.01' : '1'"
              min="0"
              :error-messages="errors.amount"
              :disabled="saving"
              :hint="currency === 'KHR' ? t('form.khrHint') : ''"
              persistent-hint
            />
          </v-col>

          <v-col cols="12" class="mt-1">
            <v-combobox
              v-model="guestFrom"
              v-model:search="locationSearchText"
              :items="locationSuggestions"
              :loading="loadingLocations"
              :label="t('form.guestFrom')"
              :error-messages="errors.guestFrom"
              :disabled="saving"
              :custom-filter="noOpFilter"
              hide-no-data
              clearable
              @update:search="onGuestFromSearch"
            />
          </v-col>
        </v-row>

        <div class="d-flex justify-end ga-2 mt-4">
          <v-btn variant="text" class="text-none" :disabled="saving" @click="close">
            {{ t('editDialog.cancel') }}
          </v-btn>
          <v-btn type="submit" color="primary" class="text-none" :loading="saving" prepend-icon="mdi-content-save-outline">
            {{ t('editDialog.saveChanges') }}
          </v-btn>
        </div>
      </form>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { useField, useForm } from 'vee-validate'
import * as yup from 'yup'
import type { WeddingCurrency, WeddingGift, WeddingGuestType, WeddingPaymentMethod } from '~/types/wedding'
import { useWeddingGift } from '~/composables/useWeddingGift'

const props = defineProps<{
  modelValue: boolean
  gift: WeddingGift | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  updated: [gift: WeddingGift]
}>()

const { t, locale } = useI18n()
const { updateGift } = useWeddingGift()
const { locationSuggestions, loadingLocations, handleSearchChange } = useLocationSuggestions()
const saving = ref(false)
const errorMsg = ref('')
const locationSearchText = ref('')

const noOpFilter = () => true

function onGuestFromSearch(val: string | null) {
  const text = val ?? ''
  locationSearchText.value = text
  if (guestFrom.value !== text) {
    guestFrom.value = text
  }
  handleSearchChange(text)
}

const validationSchema = computed(() => {
  void locale.value
  return yup.object({
    name: yup.string().transform((v) => v?.trim()).required(t('validation.nameRequired')).max(255, t('validation.nameMax')),
    currency: yup.string().oneOf(['USD', 'KHR']).required(),
    amount: yup
      .number()
      .transform((v, orig) => (orig === '' || orig === null ? NaN : Number(orig)))
      .typeError(t('validation.amountInvalid'))
      .moreThan(0, t('validation.amountPositive'))
      .test('khr-whole', t('validation.khrWholeNumber'), function (val) {
        if (val == null || Number.isNaN(val)) return true
        if (this.parent.currency === 'KHR') return Number.isInteger(val)
        return Math.round(val * 100) === Math.round(Number((val * 100).toFixed(6)))
      })
      .required(t('validation.amountRequired')),
    guestFrom: yup.string().transform((v) => v?.trim()).required(t('validation.guestFromRequired')).max(255, t('validation.guestFromMax')),
    guestType: yup.string().oneOf(['GROOM', 'BRIDE']).required(),
    paymentMethod: yup.string().oneOf(['CASH', 'QR']).required(),
  })
})

const { handleSubmit, errors, resetForm } = useForm({
  validationSchema,
  initialValues: {
    name: '',
    currency: 'USD' as WeddingCurrency,
    amount: '',
    guestFrom: '',
    guestType: 'GROOM' as WeddingGuestType,
    paymentMethod: 'CASH' as WeddingPaymentMethod,
  },
})

const { value: name } = useField<string>('name')
const { value: currency } = useField<WeddingCurrency>('currency')
const { value: amount } = useField<string>('amount')
const { value: guestFrom } = useField<string>('guestFrom')
const { value: guestType } = useField<WeddingGuestType>('guestType')
const { value: paymentMethod } = useField<WeddingPaymentMethod>('paymentMethod')

watch(
  () => [props.modelValue, props.gift] as const,
  ([open, gift]) => {
    if (open && gift) {
      errorMsg.value = ''
      resetForm({
        values: {
          name: gift.name,
          currency: gift.currency,
          amount: gift.currency === 'KHR' ? String(Math.round(gift.amount)) : String(gift.amount),
          guestFrom: gift.guestFrom,
          guestType: gift.guestType,
          paymentMethod: gift.paymentMethod || 'CASH',
        },
      })
      locationSearchText.value = gift.guestFrom
      handleSearchChange('')
    }
  },
  { immediate: true }
)

const onSubmit = handleSubmit(async (values) => {
  if (!props.gift || saving.value) return
  saving.value = true
  errorMsg.value = ''
  try {
    const updated = await updateGift(props.gift.id, {
      name: values.name.trim(),
      currency: values.currency as WeddingCurrency,
      amount: Number(values.amount),
      guestFrom: values.guestFrom.trim(),
      guestType: values.guestType as WeddingGuestType,
      paymentMethod: values.paymentMethod as WeddingPaymentMethod,
    })
    emit('updated', updated)
    emit('update:modelValue', false)
  } catch (err: any) {
    errorMsg.value = err?.message || t('editDialog.failed')
  } finally {
    saving.value = false
  }
})

function close() {
  emit('update:modelValue', false)
}
</script>
