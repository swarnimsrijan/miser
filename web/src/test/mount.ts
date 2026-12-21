import { mount, type ComponentMountingOptions } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createMemoryHistory, createRouter } from 'vue-router'
import type { Component } from 'vue'
import { createAppVuetify } from '@/app/vuetify'
import { routes } from '@/app/router'

/** Mounts a component with Vuetify, a fresh Pinia and an in-memory router. */
export async function mountWithApp<C extends Component>(component: C, options: ComponentMountingOptions<C> = {}, path = '/') {
  const pinia = createPinia()
  setActivePinia(pinia)
  const router = createRouter({ history: createMemoryHistory(), routes })
  await router.push(path)
  await router.isReady()
  const wrapper = mount(component, {
    ...options,
    global: { plugins: [createAppVuetify(), pinia, router], ...(options.global ?? {}) },
  } as ComponentMountingOptions<C>)
  return { wrapper, router, pinia }
}
