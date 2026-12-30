import km from '~/locales/km'
import en from '~/locales/en'
import { useLocaleStore, type AppLocale } from '~/stores/locale'

const messages = { km, en } as const

function resolveKey(obj: Record<string, any>, path: string): string {
  const parts = path.split('.')
  let current: any = obj
  for (const part of parts) {
    if (current && typeof current === 'object' && part in current) {
      current = current[part]
    } else {
      return path
    }
  }
  return typeof current === 'string' ? current : path
}

export function useI18n() {
  const localeStore = useLocaleStore()
  localeStore.hydrate()

  const locale = computed<AppLocale>(() => localeStore.locale)
  const isKhmer = computed(() => localeStore.locale === 'km')

  function t(key: string, params?: Record<string, string | number>): string {
    const dict = messages[localeStore.locale] ?? messages.km
    let text = resolveKey(dict as unknown as Record<string, any>, key)
    if (params) {
      Object.entries(params).forEach(([k, v]) => {
        text = text.replaceAll(`{${k}}`, String(v))
      })
    }
    return text
  }

  return {
    locale,
    isKhmer,
    t,
    setLocale: localeStore.setLocale,
    toggleLocale: localeStore.toggleLocale,
  }
}
