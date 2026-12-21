import { defineComponent, h } from 'vue'
import { flushPromises } from '@vue/test-utils'
import { VApp } from 'vuetify/components'
import { mountWithApp } from '@/test/mount'
import CategoryTree from '../components/CategoryTree.vue'
import { subCategoryLabel, subCategorySlices, type CategoryBreakdown, type CategorySlice } from '../dashboard'

// Made-up figures: a category with parts, and one without any.
const categories: CategoryBreakdown[] = [
  {
    categoryId: 1,
    category: 'Eating out',
    spent: 6000,
    transactionCount: 11,
    subCategories: [
      { subCategoryId: 2, subCategory: 'Delivery', spent: 4000, transactionCount: 7, brands: [{ brand: 'Noodle House', spent: 2500, transactionCount: 4 }] },
      { subCategoryId: 3, subCategory: 'Cafes', spent: 1500, transactionCount: 3 },
      { subCategoryId: 4, subCategory: 'No subcategory', spent: 500, transactionCount: 1 },
    ],
  },
  { categoryId: 5, category: 'Travel', spent: 4000, transactionCount: 4, subCategories: [] },
]

const props = { categories, total: 10000, colors: ['#1E6F50', '#8A5AA8', '#C06A2E'], from: '2026-12-01', to: '2026-12-31' }
const stubs = { CategoryChart: true }

async function mountTree() {
  const Host = defineComponent({ render: () => h(VApp, () => h(CategoryTree, props)) })
  const { wrapper } = await mountWithApp(Host, { global: { stubs } })
  await flushPromises()
  const chart = () => wrapper.findComponent({ name: 'CategoryChart' })
  return { wrapper, chart }
}

describe('CategoryTree', () => {
  it('shows every category in the donut and the list to start with', async () => {
    const { wrapper, chart } = await mountTree()
    expect(chart().props('slices')).toEqual([
      { category: 'Eating out', totalSpent: 6000, percent: 60 },
      { category: 'Travel', totalSpent: 4000, percent: 40 },
    ])
    expect(chart().props('label')).toBe('Spend by category')
    expect(wrapper.find('[data-test="category-Eating out"]').exists()).toBe(true)
    expect(wrapper.find('[data-test="drill-header"]').exists()).toBe(false)
  })

  it('drills the donut into a category when its slice is clicked', async () => {
    const { wrapper, chart } = await mountTree()
    chart().vm.$emit('select', 'Eating out')
    await flushPromises()

    expect(wrapper.find('[data-test="drill-header"]').text()).toContain('Eating out')
    expect(chart().props('label')).toBe('Spend in Eating out by subcategory')
    expect(chart().props('slices')).toEqual([
      { category: 'Delivery', totalSpent: 4000, percent: 66.66666666666667 },
      { category: 'Cafes', totalSpent: 1500, percent: 25 },
      { category: 'Uncategorized', totalSpent: 500, percent: 8.333333333333334 },
    ])

    // The list follows the donut: this category's parts only, no other category.
    const text = wrapper.find('[data-test="category-tree"]').text()
    expect(text).toContain('Delivery')
    expect(text).toContain('Noodle House · ₹2,500')
    expect(text).toContain('Uncategorized')
    expect(text).not.toContain('No subcategory')
    expect(wrapper.find('[data-test="category-Travel"]').exists()).toBe(false)
    // And still links out to the category's transactions.
    expect(wrapper.find('[data-test="category-tree"] a').attributes('href')).toContain('categoryId=1')
  })

  it('drills in from a category row\'s coloured dot too', async () => {
    const { wrapper, chart } = await mountTree()
    const dot = wrapper.find('[data-test="drill-Eating out"]')
    expect(dot.element.tagName).toBe('BUTTON')
    expect(dot.attributes('aria-label')).toBe('Show Eating out by subcategory')
    await dot.trigger('click')
    await flushPromises()
    expect(wrapper.find('[data-test="drill-header"]').text()).toContain('Eating out')
    expect((chart().props('slices') as CategorySlice[]).map((s) => s.category)).toEqual(['Delivery', 'Cafes', 'Uncategorized'])
  })

  it('comes back to all the categories from the back button', async () => {
    const { wrapper, chart } = await mountTree()
    chart().vm.$emit('select', 'Eating out')
    await flushPromises()

    const back = wrapper.find('[data-test="drill-back"]')
    expect(back.element.tagName).toBe('BUTTON')
    expect(back.attributes('aria-label')).toBe('Back to all categories')
    await back.trigger('click')
    await flushPromises()

    expect(wrapper.find('[data-test="drill-header"]').exists()).toBe(false)
    expect(chart().props('label')).toBe('Spend by category')
    expect((chart().props('slices') as CategorySlice[]).map((s) => s.category)).toEqual(['Eating out', 'Travel'])
    expect(wrapper.find('[data-test="category-Travel"]').exists()).toBe(true)
  })

  it('stays put for a category with nothing inside it', async () => {
    const { wrapper, chart } = await mountTree()
    expect(wrapper.find('[data-test="drill-Travel"]').attributes('disabled')).toBeDefined()
    chart().vm.$emit('select', 'Travel')
    chart().vm.$emit('select', 'Other')
    await flushPromises()
    expect(wrapper.find('[data-test="drill-header"]').exists()).toBe(false)
  })
})

describe('subCategorySlices', () => {
  it('names the API placeholder plainly', () => {
    expect(subCategoryLabel('Delivery')).toBe('Delivery')
    expect(subCategoryLabel('No subcategory')).toBe('Uncategorized')
    expect(subCategoryLabel(undefined)).toBe('Uncategorized')
  })

  it('keeps the top 7 parts and folds the rest into Other', () => {
    const subCategories = Array.from({ length: 9 }, (_, i) => ({ subCategory: `S${i}`, spent: (i + 1) * 100 }))
    const slices = subCategorySlices({ category: 'Shopping', subCategories })
    expect(slices.map((s) => s.category)).toEqual(['S8', 'S7', 'S6', 'S5', 'S4', 'S3', 'S2', 'Other'])
    expect(slices.at(-1)!.totalSpent).toBe(300)
    expect(slices.reduce((sum, s) => sum + s.percent, 0)).toBeCloseTo(100)
  })

  it('has no slices for a category without parts', () => {
    expect(subCategorySlices({ category: 'Travel', subCategories: [] })).toEqual([])
    expect(subCategorySlices({ category: 'Travel' })).toEqual([])
  })
})
