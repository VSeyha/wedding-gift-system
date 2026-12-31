import vuetify, { transformAssetUrls } from 'vite-plugin-vuetify'

export default defineNuxtConfig({
  compatibilityDate: '2025-01-01',
  devtools: { enabled: false },
  telemetry: false,
  ssr: false,

  app: {
    head: {
      title: 'វ៉េត សីហា ♥ ស ណារី — ប្រព័ន្ធគ្រប់គ្រងចំណងដៃអាពាហ៍ពិពាហ៍',
      meta: [
        { charset: 'utf-8' },
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'theme-color', content: '#253E17' },
      ],
      link: [
        { rel: 'icon', type: 'image/svg+xml', href: '/favicon.svg' },
        { rel: 'icon', type: 'image/png', sizes: '32x32', href: '/favicon-32x32.png' },
        { rel: 'icon', type: 'image/x-icon', href: '/favicon.ico' },
        { rel: 'apple-touch-icon', sizes: '180x180', href: '/apple-touch-icon.png' },
      ],
    },
  },

  css: [
    '@mdi/font/css/materialdesignicons.css',
    '@fontsource/plus-jakarta-sans/400.css',
    '@fontsource/plus-jakarta-sans/500.css',
    '@fontsource/plus-jakarta-sans/600.css',
    '@fontsource/plus-jakarta-sans/700.css',
    '@fontsource/noto-sans-khmer/400.css',
    '@fontsource/noto-sans-khmer/500.css',
    '@fontsource/noto-sans-khmer/600.css',
    '@fontsource/noto-sans-khmer/700.css',
    '@fontsource/moul/400.css',
    '@fontsource/cormorant-garamond/600.css',
    '@fontsource/cormorant-garamond/700.css',
    'vuetify/styles',
    '~/assets/styles/main.css',
  ],

  build: {
    transpile: ['vuetify'],
  },

  modules: [
    '@pinia/nuxt',
    (_options, nuxt) => {
      nuxt.hooks.hook('vite:extendConfig', (config) => {
        config.plugins?.push(vuetify({ autoImport: true }))
      })
    },
  ],

  vite: {
    vue: {
      template: {
        transformAssetUrls,
      },
    },
  },

  runtimeConfig: {
    public: {
      apiBase: '',
      wsUrl: '',
      weddingTitle: 'Wedding Gift Management',
      weddingSubtitle: 'ប្រព័ន្ធគ្រប់គ្រងចំណងដៃអាពាហ៍ពិពាហ៍',
      backendPort: '8080',
    },
  },
})
