import { filterCambodiaLocations } from '~/data/cambodiaLocations'
import { useWeddingGift } from '~/composables/useWeddingGift'

export function useLocationSuggestions() {
  const { locale } = useI18n()
  const { fetchLocationSuggestions } = useWeddingGift()

  const savedLocations = ref<string[]>([])
  const searchQuery = ref('')
  const loadingLocations = ref(false)
  let debounceTimer: ReturnType<typeof setTimeout> | null = null

  async function loadSavedLocations(q = '') {
    loadingLocations.value = true
    try {
      savedLocations.value = await fetchLocationSuggestions(q, 15)
    } finally {
      loadingLocations.value = false
    }
  }

  function handleSearchChange(value: string | null | undefined) {
    const next = (value ?? '').trim()
    searchQuery.value = next
    if (debounceTimer) clearTimeout(debounceTimer)
    debounceTimer = setTimeout(() => {
      loadSavedLocations(next)
    }, 150)
  }

  const locationSuggestions = computed<string[]>(() => {
    const merged: string[] = []
    const seen = new Set<string>()

    const addUnique = (item: string) => {
      const key = item.trim().toLowerCase()
      if (!key || seen.has(key)) return
      seen.add(key)
      merged.push(item.trim())
    }

    // 1. Previously entered locations from today's wedding (highest priority)
    const q = searchQuery.value.toLowerCase()
    for (const loc of savedLocations.value) {
      if (!q || loc.toLowerCase().includes(q)) {
        addUnique(loc)
      }
    }

    // 2. Offline Cambodia provinces, khans & districts (Khmer + English searchable)
    for (const place of filterCambodiaLocations(searchQuery.value, locale.value, 15)) {
      addUnique(place)
    }

    return merged.slice(0, 18)
  })

  onMounted(() => {
    loadSavedLocations('')
  })

  onBeforeUnmount(() => {
    if (debounceTimer) clearTimeout(debounceTimer)
  })

  return {
    locationSuggestions,
    loadingLocations,
    handleSearchChange,
    refreshSavedLocations: () => loadSavedLocations(searchQuery.value),
  }
}
