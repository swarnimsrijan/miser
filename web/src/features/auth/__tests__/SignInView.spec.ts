import { defineComponent, h } from 'vue'
import { VApp } from 'vuetify/components'
import SignInView from '@/features/auth/SignInView.vue'
import { useAuthStore } from '@/core/stores/auth'
import type { AuthClient } from '@/core/auth/auth'
import { mountWithApp } from '@/test/mount'

const Host = defineComponent({ render: () => h(VApp, () => h(SignInView)) })

describe('SignInView', () => {
  it('starts the OIDC redirect with a safe return target', async () => {
    const signIn = vi.fn(async () => {})
    const client = { signIn, getUser: async () => null, onUserChanged() {} } as unknown as AuthClient
    const { wrapper } = await mountWithApp(Host, {}, '/sign-in?from=%2Fgoals')
    await useAuthStore().init(client)
    await wrapper.find('[data-test="sign-in"]').trigger('click')
    expect(signIn).toHaveBeenCalledWith('/goals')
  })

  it('shows why the user was signed out', async () => {
    const { wrapper } = await mountWithApp(Host, {}, '/sign-in')
    useAuthStore().error = 'Your session expired. Please sign in again.'
    await wrapper.vm.$nextTick()
    expect(wrapper.text()).toContain('Your session expired')
  })
})
