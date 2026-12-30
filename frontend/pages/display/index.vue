<template>
  <WeddingDisplayScreen
    :gift="giftStore.latestGift"
    :display-mode="giftStore.displayMode"
    :ws-status="giftStore.wsStatus"
    :version="giftStore.latestGiftVersion"
  />
</template>

<script setup lang="ts">
import { useWeddingGiftStore } from '~/stores/weddingGift'
import { useWeddingGift } from '~/composables/useWeddingGift'
import { useWeddingWebSocket } from '~/composables/useWeddingWebSocket'

useHead({
  title: 'វ៉េត សីហា ♥ ស ណារី — Wedding Guest Display',
})

const giftStore = useWeddingGiftStore()
const { fetchLatestGift, fetchDisplayMode } = useWeddingGift()

useWeddingWebSocket()

onMounted(() => {
  Promise.all([fetchLatestGift(), fetchDisplayMode()])
})
</script>
