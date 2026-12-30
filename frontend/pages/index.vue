<template>
  <div class="launcher-page d-flex align-center justify-center pa-6">
    <v-card max-width="640" width="100%" class="wedding-card pa-8 text-center position-relative">
      <div class="d-flex justify-end mb-2">
        <WeddingLanguageSwitcher tone="light" />
      </div>

      <div class="launcher-emblem mx-auto mb-4 d-flex align-center justify-center">
        <v-icon icon="mdi-heart-outline" size="34" color="#E8CF87" />
      </div>

      <h1
        class="text-h4 font-weight-bold text-primary mb-2"
        :class="isKhmer ? 'font-khmer' : 'font-serif-wedding'"
      >
        {{ t('launcher.title') }}
      </h1>

      <div class="couple-chip d-inline-flex flex-column align-center px-6 py-2 mb-4">
        <span class="text-h6 font-weight-bold text-primary">{{ t('app.couplePrimary') }}</span>
        <span class="text-caption font-weight-semibold" style="color: #8A6112">{{ t('app.coupleSecondary') }}</span>
      </div>

      <p class="text-subtitle-1 mb-6" style="color: #8A6112">
        {{ t('launcher.subtitle') }}
      </p>

      <v-row dense class="mt-2">
        <v-col cols="12" sm="6">
          <v-btn
            to="/admin"
            color="primary"
            size="x-large"
            block
            class="text-none font-weight-bold py-6"
            prepend-icon="mdi-shield-account-outline"
          >
            {{ t('launcher.operatorDeskBtn') }}
          </v-btn>
        </v-col>
        <v-col cols="12" sm="6">
          <v-btn
            to="/display"
            color="secondary"
            variant="outlined"
            size="x-large"
            block
            class="text-none font-weight-bold py-6"
            prepend-icon="mdi-monitor-eye"
          >
            {{ t('launcher.displayScreenBtn') }}
          </v-btn>
        </v-col>
      </v-row>
    </v-card>
  </div>
</template>

<script setup lang="ts">
const { t, isKhmer } = useI18n()
</script>

<style scoped>
.launcher-page {
  min-height: 100vh;
  background: radial-gradient(circle at top, #F5ECE0 0%, #FAF6F0 60%, #EFE4D6 100%);
}

.launcher-emblem {
  width: 68px;
  height: 68px;
  border-radius: 20px;
  background: linear-gradient(135deg, #6B1D2F 0%, #4A1120 100%);
  border: 2px solid #C89D3C;
}

.couple-chip {
  border-radius: 999px;
  background: #FAF3E8;
  border: 1px solid rgba(200, 157, 60, 0.55);
}
</style>
