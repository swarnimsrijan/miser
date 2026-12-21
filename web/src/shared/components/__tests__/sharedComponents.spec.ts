/* eslint-disable vue/one-component-per-file -- one small host component per test */
import { defineComponent, h, ref } from 'vue'
import { VApp } from 'vuetify/components'
import FormDialog from '@/shared/components/FormDialog.vue'
import LabeledValue from '@/shared/components/LabeledValue.vue'
import MonthStepper from '@/shared/components/MonthStepper.vue'
import { mountWithApp } from '@/test/mount'
import { byTest, settle } from '@/test/fakeBackend'

describe('MonthStepper', () => {
  it('moves by month and stops at max', async () => {
    const month = ref(new Date(2026, 10, 1))
    const Host = defineComponent({
      render: () => h(MonthStepper, { modelValue: month.value, 'onUpdate:modelValue': (d: Date) => (month.value = d), max: new Date(2026, 11, 1) }),
    })
    const { wrapper } = await mountWithApp(Host)
    expect(wrapper.find('[data-test="month-label"]').text()).toBe('Nov 2026')
    await wrapper.find('[data-test="next-month"]').trigger('click')
    expect(wrapper.find('[data-test="month-label"]').text()).toBe('Dec 2026')
    expect(wrapper.find('[data-test="next-month"]').attributes('disabled')).toBeDefined()
    await wrapper.find('[data-test="prev-month"]').trigger('click')
    await wrapper.find('[data-test="prev-month"]').trigger('click')
    expect(month.value).toEqual(new Date(2026, 9, 1))
  })
})

describe('LabeledValue', () => {
  it('puts the test id on the value only and shows a dash for empty', async () => {
    const { wrapper } = await mountWithApp(defineComponent({ render: () => h('div', [h(LabeledValue, { label: 'Status', value: 'Active', valueTest: 'v' }), h(LabeledValue, { label: 'Empty' })]) }))
    expect(wrapper.find('[data-test="v"]').text()).toBe('Active')
    expect(wrapper.text()).toContain('—')
  })
})

describe('FormDialog', () => {
  it('emits submit, shows the error and closes on Cancel', async () => {
    const open = ref(true)
    const submits: number[] = []
    const Host = defineComponent({
      render: () =>
        h(VApp, () =>
          h(
            FormDialog,
            { modelValue: open.value, 'onUpdate:modelValue': (v: boolean) => (open.value = v), title: 'New thing', error: 'Nope', submitTest: 'go', onSubmit: () => submits.push(1) },
            () => h('input', { 'data-test': 'field' }),
          ),
        ),
    })
    await mountWithApp(Host, { attachTo: document.body })
    await settle()
    expect(byTest('field')).not.toBeNull()
    expect(document.body.textContent).toContain('Nope')
    byTest('go')!.click()
    expect(submits).toEqual([1])
    ;[...document.body.querySelectorAll('button')].find((b) => b.textContent?.trim() === 'Cancel')!.click()
    await settle()
    expect(open.value).toBe(false)
  })
})
