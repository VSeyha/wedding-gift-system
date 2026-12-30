<template>
  <div
    class="lang-switcher d-inline-flex align-center"
    :class="tone === 'dark' ? 'lang-switcher-dark' : 'lang-switcher-light'"
    role="group"
    aria-label="Language switcher"
  >
    <button
      type="button"
      class="lang-btn font-khmer"
      :class="{ active: locale === 'km' }"
      @click="setLocale('km')"
    >
      ខ្មែរ
    </button>
    <button
      type="button"
      class="lang-btn"
      :class="{ active: locale === 'en' }"
      @click="setLocale('en')"
    >
      EN
    </button>
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    tone?: 'dark' | 'light'
  }>(),
  {
    tone: 'dark',
  }
)

const { locale, setLocale } = useI18n()
</script>

<style scoped>
.lang-switcher {
  border-radius: 999px;
  padding: 2px;
  gap: 2px;
}

.lang-switcher-dark {
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(232, 207, 135, 0.45);
}

.lang-switcher-light {
  background: #F4ECE2;
  border: 1px solid rgba(200, 157, 60, 0.45);
}

.lang-btn {
  border: none;
  background: transparent;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 0.78rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.18s ease;
  line-height: 1.3;
}

.lang-switcher-dark .lang-btn {
  color: rgba(255, 255, 255, 0.8);
}

.lang-switcher-dark .lang-btn.active {
  background: #E8CF87;
  color: #4A1120;
}

.lang-switcher-light .lang-btn {
  color: #6B1D2F;
}

.lang-switcher-light .lang-btn.active {
  background: #6B1D2F;
  color: #FFFFFF;
}
</style>
