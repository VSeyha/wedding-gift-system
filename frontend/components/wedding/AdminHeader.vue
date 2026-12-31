<template>
  <v-app-bar flat height="72" class="admin-header px-3 px-md-6">
    <div class="d-flex align-center ga-3">
      <div class="wedding-monogram d-flex align-center justify-center">
        <v-icon icon="mdi-heart-outline" size="22" color="#E8CF87" />
      </div>
      <div>
        <div class="text-subtitle-1 font-weight-bold text-white lh-sm">
          {{ t('app.title') }}
        </div>
        <div class="text-caption" style="color: #E8CF87; opacity: 0.92">
          {{ t('app.subtitle') }}
        </div>
      </div>
    </div>

    <div class="d-none d-md-flex align-center ga-2 ml-6">
      <v-btn
        to="/admin"
        variant="text"
        :class="isRouteActive('/admin', true) ? 'nav-btn-active' : 'nav-btn'"
        prepend-icon="mdi-view-dashboard-outline"
        class="text-none"
      >
        {{ t('nav.operatorDesk') }}
      </v-btn>
      <v-btn
        to="/admin/gifts"
        variant="text"
        :class="isRouteActive('/admin/gifts', false) ? 'nav-btn-active' : 'nav-btn'"
        prepend-icon="mdi-table-large"
        class="text-none"
      >
        {{ t('nav.giftRecords') }}
      </v-btn>
      <v-btn
        href="/display"
        target="_blank"
        variant="outlined"
        color="#E8CF87"
        size="small"
        class="ml-1 text-none"
        prepend-icon="mdi-monitor-eye"
      >
        {{ t('nav.displayScreen') }}
      </v-btn>
    </div>

    <v-spacer />

    <div class="d-flex align-center ga-2 ga-md-3">
      <!-- Current Date & Time -->
      <div class="d-none d-xl-flex flex-column align-end mr-1 text-white">
        <span class="text-caption font-weight-medium" style="opacity: 0.92">
          {{ currentDateText }}
        </span>
        <span class="text-body-2 font-weight-bold" style="color: #E8CF87; letter-spacing: 0.4px">
          {{ currentTimeText }}
        </span>
      </div>

      <!-- Language Switcher (Khmer default / English) -->
      <WeddingLanguageSwitcher tone="dark" />

      <!-- WebSocket Connection Status -->
      <v-chip
        :color="wsBadge.color"
        variant="flat"
        size="small"
        class="font-weight-semibold px-3"
      >
        <v-icon :icon="wsBadge.icon" start size="14" />
        {{ wsBadge.label }}
      </v-chip>

      <!-- Operator Account Menu -->
      <v-menu location="bottom end">
        <template #activator="{ props }">
          <v-btn
            v-bind="props"
            variant="tonal"
            color="#E8CF87"
            size="small"
            class="px-3 text-none"
          >
            <v-icon icon="mdi-account-circle-outline" start size="18" />
            <span class="d-none d-sm-inline">{{ operatorName }}</span>
            <v-icon icon="mdi-chevron-down" end size="16" />
          </v-btn>
        </template>
        <v-list density="compact" min-width="210" rounded="lg">
          <v-list-item>
            <v-list-item-title class="font-weight-bold d-flex align-center ga-2">
              <span>{{ operatorName }}</span>
              <v-chip
                size="x-small"
                variant="tonal"
                :color="authStore.isAdmin ? 'secondary' : 'primary'"
                class="font-weight-bold"
              >
                {{ authStore.isAdmin ? t('nav.roleAdmin') : t('nav.roleOperator') }}
              </v-chip>
            </v-list-item-title>
            <v-list-item-subtitle>@{{ authStore.operator?.username || 'operator' }}</v-list-item-subtitle>
          </v-list-item>
          <v-divider class="my-1" />
          <v-list-item class="d-md-none" to="/admin" prepend-icon="mdi-view-dashboard-outline" :title="t('nav.operatorDesk')" />
          <v-list-item class="d-md-none" to="/admin/gifts" prepend-icon="mdi-table-large" :title="t('nav.giftRecords')" />
          <v-list-item
            class="d-md-none"
            href="/display"
            target="_blank"
            prepend-icon="mdi-monitor-eye"
            :title="t('nav.openDisplayScreen')"
          />
          <v-divider class="d-md-none my-1" />
          <v-list-item
            prepend-icon="mdi-logout"
            :title="t('nav.signOut')"
            base-color="error"
            @click="handleLogout"
          />
        </v-list>
      </v-menu>
    </div>
  </v-app-bar>
</template>

<script setup lang="ts">
import { useAuthStore } from '~/stores/auth'
import { useWeddingGiftStore } from '~/stores/weddingGift'

const { t, locale } = useI18n()
const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const giftStore = useWeddingGiftStore()

const operatorName = computed(() => authStore.operator?.fullName || authStore.operator?.username || 'Operator')

const now = ref(new Date())
let clockTimer: ReturnType<typeof setInterval> | null = null

const currentDateText = computed(() =>
  new Intl.DateTimeFormat(locale.value === 'km' ? 'km-KH' : 'en-GB', {
    weekday: 'short',
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(now.value)
)

const currentTimeText = computed(() =>
  new Intl.DateTimeFormat('en-GB', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: true,
  }).format(now.value)
)

const wsBadge = computed(() => {
  if (giftStore.wsStatus === 'connected') {
    return { label: t('ws.connected'), color: 'success', icon: 'mdi-wifi' }
  }
  if (giftStore.wsStatus === 'connecting') {
    return { label: t('ws.connecting'), color: 'warning', icon: 'mdi-wifi-sync' }
  }
  return { label: t('ws.disconnected'), color: 'error', icon: 'mdi-wifi-off' }
})

function isRouteActive(path: string, exact: boolean): boolean {
  return exact ? route.path === path : route.path.startsWith(path)
}

function handleLogout() {
  authStore.logout()
  router.push('/login')
}

onMounted(() => {
  clockTimer = setInterval(() => {
    now.value = new Date()
  }, 1000)
})

onBeforeUnmount(() => {
  if (clockTimer) clearInterval(clockTimer)
})
</script>

<style scoped>
.admin-header {
  background: linear-gradient(135deg, #253E17 0%, #3B5E28 62%, #1E3312 100%) !important;
  border-bottom: 2px solid #C89D3C;
}

.wedding-monogram {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: rgba(200, 157, 60, 0.16);
  border: 1px solid rgba(232, 207, 135, 0.45);
}

.nav-btn {
  color: rgba(255, 255, 255, 0.85) !important;
  font-weight: 500;
}

.nav-btn-active {
  color: #E8CF87 !important;
  background: rgba(232, 207, 135, 0.14) !important;
  font-weight: 600;
}

.lh-sm {
  line-height: 1.25;
}
</style>
