<template>
  <div class="login-root d-flex align-center justify-center pa-4">
    <v-card max-width="440" width="100%" class="wedding-card pa-7">
      <div class="d-flex justify-end mb-2">
        <WeddingLanguageSwitcher tone="light" />
      </div>

      <div class="text-center mb-6">
        <div class="login-emblem mx-auto mb-4 d-flex align-center justify-center">
          <v-icon icon="mdi-heart-outline" size="30" color="#E8CF87" />
        </div>
        <h1
          class="text-h5 font-weight-bold text-primary"
          :class="isKhmer ? 'font-khmer' : 'font-serif-wedding'"
        >
          {{ t('login.title') }}
        </h1>
        <div class="login-couple-pill d-inline-flex flex-column align-center px-5 py-1 mt-2">
          <span class="text-subtitle-2 font-weight-bold text-primary">{{ t('app.couplePrimary') }}</span>
          <span class="text-caption" style="color: #8A6112">{{ t('app.coupleSecondary') }}</span>
        </div>
        <p class="text-caption mt-2 mb-0" style="color: #7A5B62">
          {{ t('login.subtitle') }}
        </p>
      </div>

      <v-alert
        v-if="errorMessage"
        type="error"
        variant="tonal"
        density="compact"
        class="mb-4"
      >
        {{ errorMessage }}
      </v-alert>

      <form @submit.prevent="handleLogin">
        <v-text-field
          v-model="username"
          :label="t('login.username')"
          prepend-inner-icon="mdi-account-outline"
          autocomplete="username"
          :disabled="loading"
          required
          class="mb-2"
        />

        <v-text-field
          v-model="password"
          :label="t('login.password')"
          prepend-inner-icon="mdi-lock-outline"
          :type="showPassword ? 'text' : 'password'"
          :append-inner-icon="showPassword ? 'mdi-eye-off-outline' : 'mdi-eye-outline'"
          autocomplete="current-password"
          :disabled="loading"
          required
          @click:append-inner="showPassword = !showPassword"
        />

        <v-btn
          type="submit"
          color="primary"
          size="large"
          block
          class="mt-4 font-weight-bold text-none"
          :loading="loading"
          prepend-icon="mdi-login"
        >
          {{ t('login.submit') }}
        </v-btn>
      </form>

      <v-divider class="my-5" />

      <div class="text-center">
        <v-btn
          to="/display"
          variant="text"
          color="primary"
          size="small"
          class="text-none"
          prepend-icon="mdi-monitor-eye"
        >
          {{ t('login.openDisplay') }}
        </v-btn>
      </div>
    </v-card>
  </div>
</template>

<script setup lang="ts">
import { useAuthStore } from '~/stores/auth'

const { t, isKhmer } = useI18n()
const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const username = ref('admin')
const password = ref('')
const showPassword = ref(false)
const loading = ref(false)
const errorMessage = ref('')

onMounted(() => {
  authStore.hydrate()
  if (authStore.isAuthenticated) {
    router.replace('/admin')
  }
})

async function handleLogin() {
  if (!username.value.trim() || !password.value) {
    errorMessage.value = t('login.requiredError')
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    await authStore.login(username.value, password.value)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/admin'
    await router.push(redirect)
  } catch (err: any) {
    errorMessage.value = err?.data?.message || t('login.invalidError')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-root {
  min-height: 100vh;
  background:
    radial-gradient(circle at top right, rgba(200, 157, 60, 0.16), transparent 45%),
    linear-gradient(155deg, #4A1120 0%, #6B1D2F 50%, #3A0D18 100%);
}

.login-emblem {
  width: 60px;
  height: 60px;
  border-radius: 18px;
  background: linear-gradient(135deg, #6B1D2F 0%, #4A1120 100%);
  border: 2px solid #C89D3C;
}

.login-couple-pill {
  border-radius: 999px;
  background: #FAF3E8;
  border: 1px solid rgba(200, 157, 60, 0.5);
}
</style>
