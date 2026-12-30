import { defineStore } from 'pinia'

export type AppLocale = 'km' | 'en'

const LOCALE_STORAGE_KEY = 'wedding_gift_locale'

export const useLocaleStore = defineStore('locale', () => {
  // Default language is Khmer ('km')
  const locale = ref<AppLocale>('km')
  const initialized = ref(false)

  function applyDocumentLang(lang: AppLocale) {
    if (typeof document !== 'undefined') {
      document.documentElement.lang = lang
    }
  }

  function hydrate() {
    if (initialized.value || typeof window === 'undefined') return

    // Allow optional URL override (e.g. /display?lang=en or ?lang=km)
    const params = new URLSearchParams(window.location.search)
    const queryLang = params.get('lang')
    if (queryLang === 'km' || queryLang === 'en') {
      locale.value = queryLang
      localStorage.setItem(LOCALE_STORAGE_KEY, queryLang)
    } else {
      const saved = localStorage.getItem(LOCALE_STORAGE_KEY)
      if (saved === 'km' || saved === 'en') {
        locale.value = saved
      } else {
        locale.value = 'km'
      }
    }

    applyDocumentLang(locale.value)

    // Sync locale automatically across open tabs (e.g. /admin -> /display on second monitor)
    window.addEventListener('storage', (event) => {
      if (event.key === LOCALE_STORAGE_KEY && (event.newValue === 'km' || event.newValue === 'en')) {
        locale.value = event.newValue
        applyDocumentLang(event.newValue)
      }
    })

    initialized.value = true
  }

  function setLocale(next: AppLocale) {
    locale.value = next
    if (typeof window !== 'undefined') {
      localStorage.setItem(LOCALE_STORAGE_KEY, next)
    }
    applyDocumentLang(next)
  }

  function toggleLocale() {
    setLocale(locale.value === 'km' ? 'en' : 'km')
  }

  return {
    locale,
    initialized,
    hydrate,
    setLocale,
    toggleLocale,
  }
})
