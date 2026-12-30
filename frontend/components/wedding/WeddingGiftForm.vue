<template>
  <v-card class="wedding-card pa-5 pa-md-6">
    <div class="d-flex align-center justify-space-between mb-4">
      <div>
        <h2 class="text-h6 font-weight-bold text-primary">
          {{ t('form.title') }}
        </h2>
        <p class="text-caption text-medium-emphasis mb-0">
          {{ t('form.subtitle') }}
        </p>
      </div>
      <v-chip size="small" variant="tonal" color="secondary" class="font-weight-semibold">
        <v-icon icon="mdi-shield-check-outline" start size="15" />
        {{ t('form.duplicateSafe') }}
      </v-chip>
    </div>

    <v-alert
      v-if="submitError"
      type="error"
      variant="tonal"
      density="compact"
      closable
      class="mb-4"
      @click:close="submitError = ''"
    >
      {{ submitError }}
    </v-alert>

    <form @submit.prevent="onSubmit" novalidate>
      <v-row dense>
        <!-- Guest Name -->
        <v-col cols="12">
          <v-text-field
            ref="nameInputRef"
            v-model="name"
            :label="t('form.guestName')"
            :placeholder="t('form.guestNamePlaceholder')"
            prepend-inner-icon="mdi-account-outline"
            :error-messages="errors.name"
            :disabled="submitting"
            autocomplete="off"
            @blur="nameBlur"
          />
        </v-col>

        <!-- Guest Type -->
        <v-col cols="12" sm="6">
          <div class="text-caption font-weight-semibold text-medium-emphasis mb-1">
            {{ t('form.guestType') }}
          </div>
          <v-btn-toggle
            v-model="guestType"
            mandatory
            divided
            color="primary"
            variant="outlined"
            class="w-100 guest-type-toggle"
            :disabled="submitting"
          >
            <v-btn value="GROOM" class="flex-grow-1 text-none" height="44">
              <v-icon icon="mdi-account-tie" start size="18" />
              {{ t('form.groom') }}
            </v-btn>
            <v-btn value="BRIDE" class="flex-grow-1 text-none" height="44">
              <v-icon icon="mdi-flower-tulip-outline" start size="18" />
              {{ t('form.bride') }}
            </v-btn>
          </v-btn-toggle>
          <div v-if="errors.guestType" class="text-caption text-error mt-1">
            {{ errors.guestType }}
          </div>
        </v-col>

        <!-- Currency -->
        <v-col cols="12" sm="6">
          <div class="text-caption font-weight-semibold text-medium-emphasis mb-1">
            {{ t('form.currency') }}
          </div>
          <v-btn-toggle
            v-model="currency"
            mandatory
            divided
            color="secondary"
            variant="outlined"
            class="w-100 currency-toggle"
            :disabled="submitting"
          >
            <v-btn value="USD" class="flex-grow-1 text-none font-weight-bold" height="44">
              USD ($)
            </v-btn>
            <v-btn value="KHR" class="flex-grow-1 text-none font-weight-bold" height="44">
              KHR (៛)
            </v-btn>
          </v-btn-toggle>
          <div v-if="errors.currency" class="text-caption text-error mt-1">
            {{ errors.currency }}
          </div>
        </v-col>

        <!-- Payment Method (Cash / QR) -->
        <v-col cols="12" class="mt-2">
          <div class="text-caption font-weight-semibold text-medium-emphasis mb-1">
            {{ t('form.paymentMethod') }}
          </div>
          <v-btn-toggle
            v-model="paymentMethod"
            mandatory
            divided
            color="primary"
            variant="outlined"
            class="w-100"
            :disabled="submitting"
          >
            <v-btn value="CASH" class="flex-grow-1 text-none font-weight-semibold" height="44">
              <v-icon icon="mdi-cash" start size="18" />
              {{ t('form.cash') }}
            </v-btn>
            <v-btn value="QR" class="flex-grow-1 text-none font-weight-semibold" height="44">
              <v-icon icon="mdi-qrcode" start size="18" />
              {{ t('form.qr') }}
            </v-btn>
          </v-btn-toggle>
          <div v-if="errors.paymentMethod" class="text-caption text-error mt-1">
            {{ errors.paymentMethod }}
          </div>
        </v-col>

        <!-- Amount -->
        <v-col cols="12" class="mt-2">
          <v-text-field
            v-model="amount"
            :label="currency === 'USD' ? t('form.amountUsd') : t('form.amountKhr')"
            :placeholder="currency === 'USD' ? t('form.amountUsdPlaceholder') : t('form.amountKhrPlaceholder')"
            :prefix="currency === 'USD' ? '$' : '៛'"
            type="number"
            :step="currency === 'USD' ? '0.01' : '1'"
            min="0"
            inputmode="decimal"
            :error-messages="errors.amount"
            :disabled="submitting"
            :hint="currency === 'KHR' ? t('form.khrHint') : t('form.usdHint')"
            persistent-hint
            @blur="amountBlur"
          />

          <!-- Quick amount chips for fast wedding-day entry -->
          <div class="d-flex flex-wrap ga-2 mt-2 mb-2">
            <v-chip
              v-for="preset in amountPresets"
              :key="preset"
              size="small"
              variant="tonal"
              color="primary"
              class="cursor-pointer font-weight-medium"
              :disabled="submitting"
              @click="amount = String(preset)"
            >
              {{ currency === 'USD' ? `$${preset}` : `${preset.toLocaleString()} ៛` }}
            </v-chip>
          </div>
        </v-col>

        <!-- Guest From (Offline Autocomplete + Free Text) -->
        <v-col cols="12">
          <v-combobox
            v-model="guestFrom"
            v-model:search="locationSearchText"
            :items="locationSuggestions"
            :loading="loadingLocations"
            :label="t('form.guestFrom')"
            :placeholder="t('form.guestFromPlaceholder')"
            prepend-inner-icon="mdi-map-marker-outline"
            :error-messages="errors.guestFrom"
            :disabled="submitting"
            :custom-filter="noOpFilter"
            hide-no-data
            clearable
            autocomplete="off"
            @update:search="onGuestFromSearch"
            @blur="guestFromBlur"
          />
        </v-col>
      </v-row>

      <div class="d-flex align-center ga-3 mt-4">
        <v-btn
          type="submit"
          color="primary"
          size="large"
          class="flex-grow-1 font-weight-bold text-none"
          :loading="submitting"
          :disabled="submitting"
          prepend-icon="mdi-content-save-check-outline"
        >
          {{ t('form.saveGift') }}
        </v-btn>
        <v-btn
          type="button"
          variant="outlined"
          color="primary"
          size="large"
          class="text-none"
          :disabled="submitting"
          prepend-icon="mdi-refresh"
          @click="handleReset"
        >
          {{ t('form.resetForm') }}
        </v-btn>
      </div>
    </form>
  </v-card>
</template>

<script setup lang="ts">
import { useField, useForm } from 'vee-validate'
import * as yup from 'yup'
import {
  generateClientRequestId,
  type WeddingCurrency,
  type WeddingGift,
  type WeddingGuestType,
  type WeddingPaymentMethod,
} from '~/types/wedding'
import { useWeddingGift } from '~/composables/useWeddingGift'

const emit = defineEmits<{
  saved: [gift: WeddingGift]
}>()

const { t, locale } = useI18n()
const { createGift } = useWeddingGift()
const { locationSuggestions, loadingLocations, handleSearchChange, refreshSavedLocations } = useLocationSuggestions()
const nameInputRef = ref<any>(null)
const submitting = ref(false)
const submitError = ref('')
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

// Persistent idempotency key per form draft; rotated ONLY after successful save or manual reset
const currentRequestId = ref<string>(generateClientRequestId())

const validationSchema = computed(() => {
  // Touch locale.value so Yup messages update reactively when switching language
  void locale.value
  return yup.object({
    name: yup
      .string()
      .transform((v) => (typeof v === 'string' ? v.trim() : v))
      .required(t('validation.nameRequired'))
      .max(255, t('validation.nameMax')),
    currency: yup
      .string()
      .oneOf(['USD', 'KHR'], t('validation.currencyInvalid'))
      .required(t('validation.currencyRequired')),
    amount: yup
      .number()
      .transform((value, originalValue) => (originalValue === '' || originalValue === null ? NaN : Number(originalValue)))
      .typeError(t('validation.amountInvalid'))
      .moreThan(0, t('validation.amountPositive'))
      .test('khr-whole-number', t('validation.khrWholeNumber'), function (val) {
        if (val == null || Number.isNaN(val)) return true
        if (this.parent.currency === 'KHR') {
          return Number.isInteger(val)
        }
        return Math.round(val * 100) === Math.round(Number((val * 100).toFixed(6)))
      })
      .required(t('validation.amountRequired')),
    guestFrom: yup
      .string()
      .transform((v) => (typeof v === 'string' ? v.trim() : v))
      .required(t('validation.guestFromRequired'))
      .max(255, t('validation.guestFromMax')),
    guestType: yup
      .string()
      .oneOf(['GROOM', 'BRIDE'], t('validation.guestTypeInvalid'))
      .required(t('validation.guestTypeRequired')),
    paymentMethod: yup
      .string()
      .oneOf(['CASH', 'QR'], t('validation.paymentMethodInvalid'))
      .required(t('validation.paymentMethodRequired')),
  })
})

const { handleSubmit, errors, resetForm } = useForm({
  validationSchema,
  initialValues: {
    name: '',
    currency: 'KHR' as WeddingCurrency,
    amount: '',
    guestFrom: '',
    guestType: 'BRIDE' as WeddingGuestType,
    paymentMethod: 'CASH' as WeddingPaymentMethod,
  },
})

const { value: name, handleBlur: nameBlur } = useField<string>('name')
const { value: currency } = useField<WeddingCurrency>('currency')
const { value: amount, handleBlur: amountBlur } = useField<string>('amount')
const { value: guestFrom, handleBlur: guestFromBlur } = useField<string>('guestFrom')
const { value: guestType } = useField<WeddingGuestType>('guestType')
const { value: paymentMethod } = useField<WeddingPaymentMethod>('paymentMethod')

const amountPresets = computed(() =>
  currency.value === 'USD'
    ? [20, 30, 50, 100, 200]
    : [40000, 80000, 100000, 200000, 400000]
)

function focusNameInput() {
  nextTick(() => {
    const el = nameInputRef.value?.$el?.querySelector('input') as HTMLInputElement | null
    el?.focus()
  })
}

const onSubmit = handleSubmit(async (values) => {
  if (submitting.value) return
  submitting.value = true
  submitError.value = ''

  try {
    const numericAmount = Number(values.amount)
    const created = await createGift({
      name: values.name.trim(),
      currency: values.currency as WeddingCurrency,
      amount: numericAmount,
      guestFrom: values.guestFrom.trim(),
      guestType: values.guestType as WeddingGuestType,
      paymentMethod: values.paymentMethod as WeddingPaymentMethod,
      clientRequestId: currentRequestId.value,
    })

    // Clear form ONLY after successful save, rotate UUID, and focus Guest Name
    const preservedCurrency = values.currency as WeddingCurrency
    const preservedGuestType = values.guestType as WeddingGuestType
    const preservedPaymentMethod = values.paymentMethod as WeddingPaymentMethod
    resetForm({
      values: {
        name: '',
        currency: preservedCurrency,
        amount: '',
        guestFrom: '',
        guestType: preservedGuestType,
        paymentMethod: preservedPaymentMethod,
      },
    })
    locationSearchText.value = ''
    handleSearchChange('')
    currentRequestId.value = generateClientRequestId()
    refreshSavedLocations()
    emit('saved', created)
    focusNameInput()
  } catch (err: any) {
    // Do NOT clear form on API failure so operator never loses typed data
    submitError.value = err?.message || t('form.saveError')
  } finally {
    submitting.value = false
  }
})

function handleReset() {
  submitError.value = ''
  resetForm({
    values: {
      name: '',
      currency: 'KHR',
      amount: '',
      guestFrom: '',
      guestType: 'BRIDE',
      paymentMethod: 'CASH',
    },
  })
  locationSearchText.value = ''
  handleSearchChange('')
  currentRequestId.value = generateClientRequestId()
  focusNameInput()
}

onMounted(() => {
  focusNameInput()
})
</script>
