import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'

export default defineNuxtPlugin((nuxtApp) => {
  const vuetify = createVuetify({
    components,
    directives,
    theme: {
      defaultTheme: 'weddingTheme',
      themes: {
        weddingTheme: {
          dark: false,
          colors: {
            primary: '#3B5E28',
            secondary: '#C89D3C',
            accent: '#557A35',
            background: '#F7F8F0',
            surface: '#FFFFFF',
            'surface-variant': '#253E17',
            'on-surface-variant': '#FFFFFF',
            info: '#2B5F82',
            success: '#2E6F40',
            warning: '#C57B1C',
            error: '#B3261E',
          },
        },
      },
    },
    defaults: {
      VBtn: {
        rounded: 'lg',
        elevation: 0,
      },
      VCard: {
        rounded: 'xl',
      },
      VTextField: {
        variant: 'outlined',
        density: 'comfortable',
        color: 'primary',
      },
      VSelect: {
        variant: 'outlined',
        density: 'comfortable',
        color: 'primary',
      },
      VCombobox: {
        variant: 'outlined',
        density: 'comfortable',
        color: 'primary',
      },
    },
  })

  nuxtApp.vueApp.use(vuetify)
})
