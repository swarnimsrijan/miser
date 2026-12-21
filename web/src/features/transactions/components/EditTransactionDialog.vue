<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useApi, unwrap } from '@/core/api/client'
import { toApiError } from '@/core/api/errors'
import { formatDate, formatINR } from '@/shared/utils/format'
import { sortByName, type Category, type SubCategory, type Transaction } from '../filters'

/**
 * Recategorize a transaction (PATCH /category) and mark it as a transfer between
 * own accounts (PATCH /transfer). Emits the updated transaction.
 */
const props = defineProps<{ transaction: Transaction | null; categories: Category[] }>()
const emit = defineEmits<{ updated: [tx: Transaction]; close: [] }>()
const api = useApi()

const categoryId = ref<number | null>(null)
const subCategoryId = ref<number | null>(null)
const transfer = ref(false)
const subCategories = ref<SubCategory[]>([])
const subLoading = ref(false)
const saving = ref(false)
const error = ref<string | null>(null)
let subSeq = 0

const open = computed(() => props.transaction !== null)
const categoryItems = computed(() => props.categories.map((c) => ({ title: c.name ?? `#${c.id}`, value: c.id as number })))
const subItems = computed(() => [{ title: 'None', value: null as number | null }, ...subCategories.value.map((s) => ({ title: s.name ?? `#${s.id}`, value: s.id as number | null }))])

watch(
  () => props.transaction,
  (t) => {
    if (!t) return
    categoryId.value = t.categoryId ?? null
    subCategoryId.value = t.subCategoryId ?? null
    transfer.value = t.transfer ?? false
    error.value = null
    void loadSubCategories(categoryId.value)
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
    if (categoryId.value != null && (categoryId.value !== (t.categoryId ?? null) || subCategoryId.value !== (t.subCategoryId ?? null))) {
      updated = await unwrap(
        api.PATCH('/api/transactions/{id}/category', {
          params: { path: { id: t.id } },
          body: { categoryId: categoryId.value, ...(subCategoryId.value != null ? { subCategoryId: subCategoryId.value } : {}) },
        }),
      )
    }
    if (transfer.value !== (t.transfer ?? false)) {
      updated = await unwrap(api.PATCH('/api/transactions/{id}/transfer', { params: { path: { id: t.id } }, body: { transfer: transfer.value } }))
    }
    emit('updated', updated)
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
