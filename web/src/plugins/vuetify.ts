import 'vuetify/styles'
import { createVuetify } from 'vuetify'
import { aliases, mdi } from 'vuetify/iconsets/mdi-svg'

const brand = {
  primary: '#2E7D5B', // money green
  secondary: '#4F6B8A',
  error: '#C62828',
  warning: '#B26A00',
  success: '#2E7D32',
  info: '#1565C0',
}

export function createAppVuetify(initialTheme: 'light' | 'dark' = 'light') {
  return createVuetify({
    icons: { defaultSet: 'mdi', aliases, sets: { mdi } },
    theme: {
      defaultTheme: initialTheme,
      themes: {
        light: { dark: false, colors: { ...brand, background: '#F7F8F6', surface: '#FFFFFF' } },
        dark: { dark: true, colors: { ...brand, primary: '#6FCF97', background: '#121513', surface: '#1B1F1C' } },
      },
    },
    defaults: {
      VCard: { rounded: 'lg' },
      VBtn: { rounded: 'lg' },
      VTextField: { variant: 'outlined', density: 'comfortable' },
      VSelect: { variant: 'outlined', density: 'comfortable' },
      VAutocomplete: { variant: 'outlined', density: 'comfortable' },
    },
  })
}
