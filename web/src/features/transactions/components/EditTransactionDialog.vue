<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import { formatDate, formatINR } from '@/shared/utils/format'
import { sortByName, type Category, type SubCategory, type Transaction } from '../filters'
import { brandSuggestions } from '../brands'

/**
 * Recategorize a transaction and mark it as a transfer between own accounts.
 * By default the category is saved as a payee rule (POST /api/payee-rules):
 * every transaction from the same payee, by any payment method, and future
 * imports get it too. Emits `updated` for one row, `updatedMany` when a rule ran.
 */
const props = defineProps<{ transaction: Transaction | null; categories: Category[] }>()
const emit = defineEmits<{ updated: [tx: Transaction]; updatedMany: [count: number]; close: [] }>()
const api = useApi()

const categoryId = ref<number | null>(null)
const subCategoryId = ref<number | null>(null)
const transfer = ref(false)
const brand = ref<string | null>(null)
const applyToPayee = ref(true)
const payee = ref<{ pattern: string; matchingTransactions: number } | null>(null)
let previewSeq = 0
const subCategories = ref<SubCategory[]>([])
const subLoading = ref(false)
const saving = ref(false)
const error = ref<string | null>(null)
let subSeq = 0

const open = computed(() => props.transaction !== null)
const categoryItems = computed(() => props.categories.map((c) => ({ title: c.name ?? `#${c.id}`, value: c.id as number })))
const categoryName = computed(() => props.categories.find((c) => c.id === categoryId.value)?.name)
const subName = computed(() => subCategories.value.find((s) => s.id === subCategoryId.value)?.name)
const brandItems = computed(() => brandSuggestions(categoryName.value, subName.value))
const payeeLabel = computed(() => {
  const p = payee.value
  if (!p) return ''
  const n = p.matchingTransactions
  return `Apply to ${n === 1 ? 'this and future' : `all ${n}`} transactions from “${p.pattern}”${n === 1 ? '' : ' and future ones'}`
})
const subItems = computed(() => [{ title: 'None', value: null as number | null }, ...subCategories.value.map((s) => ({ title: s.name ?? `#${s.id}`, value: s.id as number | null }))])

watch(
  () => props.transaction,
  (t) => {
    if (!t) return
    categoryId.value = t.categoryId ?? null
    subCategoryId.value = t.subCategoryId ?? null
    transfer.value = t.transfer ?? false
    brand.value = t.brand ?? null
    applyToPayee.value = true
    error.value = null
    void loadSubCategories(categoryId.value)
    void loadPayee(t.id)
  },
  { immediate: true },
)

async function loadSubCategories(id: number | null) {
  const mine = ++subSeq
  subCategories.value = []
  if (id == null) return
  subLoading.value = true
  try {
    const list = sortByName(await unwrap(api.GET('/api/categories/{id}/subcategories', { params: { path: { id } } })))
    if (mine === subSeq) subCategories.value = list
  } catch {
    // Subcategories are optional; the category can still be saved.
  } finally {
    if (mine === subSeq) subLoading.value = false
  }
}

async function loadPayee(id: number | undefined) {
  const mine = ++previewSeq
  payee.value = null
  if (id == null) return
  try {
    const p = await unwrap(api.GET('/api/payee-rules/preview', { params: { query: { transactionId: id } } }))
    if (mine === previewSeq && p.pattern) payee.value = { pattern: p.pattern, matchingTransactions: p.matchingTransactions ?? 0 }
  } catch {
    // No payee to match (e.g. an empty description): only this transaction is updated.
  }
}

function onCategory(id: number | null) {
  categoryId.value = id
  subCategoryId.value = null
  void loadSubCategories(id)
}

async function save() {
  const t = props.transaction
  if (!t?.id) return
  saving.value = true
  error.value = null
  try {
    let updated = t
    let ruleCount: number | null = null
    const brandValue = brand.value?.trim() ?? ''
    const changed =
      categoryId.value !== (t.categoryId ?? null) || subCategoryId.value !== (t.subCategoryId ?? null) || brandValue !== (t.brand ?? '')
    if (categoryId.value != null && applyToPayee.value && payee.value) {
      // Saved even when unchanged here, so the other payment methods follow this one.
      const res = await unwrap(
        api.POST('/api/payee-rules', {
          body: {
            transactionId: t.id,
            categoryId: categoryId.value,
            ...(subCategoryId.value != null ? { subCategoryId: subCategoryId.value } : {}),
            ...(brandValue ? { brand: brandValue } : {}),
          },
        }),
      )
      ruleCount = res.updatedTransactions ?? 0
    } else if (categoryId.value != null && changed) {
      updated = await unwrap(
        api.PATCH('/api/transactions/{id}/category', {
          params: { path: { id: t.id } },
          body: {
            categoryId: categoryId.value,
            ...(subCategoryId.value != null ? { subCategoryId: subCategoryId.value } : {}),
            ...(brandValue !== (t.brand ?? '') ? { brand: brandValue } : {}),
          },
        }),
      )
    }
    if (transfer.value !== (t.transfer ?? false)) {
      updated = await unwrap(api.PATCH('/api/transactions/{id}/transfer', { params: { path: { id: t.id } }, body: { transfer: transfer.value } }))
    }
    if (ruleCount !== null) emit('updatedMany', ruleCount)
    else emit('updated', updated)
  } catch (e) {
    error.value = toApiError(e).message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <v-dialog :model-value="open" max-width="480" @update:model-value="(v: boolean) => !v && emit('close')">
    <v-card v-if="transaction" :title="transaction.merchant || transaction.description || 'Transaction'" data-test="edit-dialog">
      <v-card-subtitle class="pb-2">
        {{ formatDate(transaction.transactionDate) }} · {{ formatINR(transaction.amount) }}
        {{ transaction.transactionType === 'CREDIT' ? 'in' : 'out' }}
      </v-card-subtitle>
      <v-card-text>
        <p v-if="transaction.description && transaction.description !== transaction.merchant" class="text-body-medium text-medium-emphasis mb-4">
          {{ transaction.description }}
        </p>
        <v-select :model-value="categoryId" label="Category" :items="categoryItems" data-test="edit-category" @update:model-value="onCategory" />
        <v-select
          v-if="categoryId != null && (subLoading || subCategories.length > 0)"
          v-model="subCategoryId"
          label="Subcategory (optional)"
          :items="subItems"
          :loading="subLoading"
          data-test="edit-subcategory"
        />
        <v-combobox
          v-model="brand"
          label="Brand (optional)"
          :items="brandItems"
          hint="e.g. Zomato or Swiggy for a food-delivery payee"
          persistent-hint
          clearable
          class="mb-2"
          data-test="edit-brand"
        />
        <v-switch
          v-if="payee"
          v-model="applyToPayee"
          color="primary"
          :label="payeeLabel"
          messages="Any payment method: UPI, card or another bank"
          inset
          data-test="edit-apply-payee"
        />
        <v-switch
          v-model="transfer"
          color="primary"
          label="Transfer between my accounts"
          messages="Excluded from income and spending totals"
          inset
          data-test="edit-transfer"
        />
        <p v-if="error" class="text-error text-body-medium mt-2 mb-0" role="alert">{{ error }}</p>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" :disabled="saving" @click="emit('close')">Cancel</v-btn>
        <v-btn color="primary" variant="flat" :loading="saving" data-test="edit-save" @click="save">Save</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
