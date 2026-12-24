<script setup lang="ts">
import { ref, watch } from 'vue'
import { mdiRestore } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import AsyncView from '@/shared/components/AsyncView.vue'
import { LABELS, byCategory, type HealthLabel, type HealthLabelResponse } from '../health'

/** Pick healthy, neutral or unhealthy for each sub-category; saved as soon as it changes. */
const open = defineModel<boolean>({ required: true })
const emit = defineEmits<{ saved: [] }>()

const api = useApi()
const labels = useAsync(() => unwrap(api.GET('/api/health-labels')))
watch(open, (o) => o && void labels.run())
const error = ref<string | null>(null)
const saving = ref<number | null>(null)

async function save(item: HealthLabelResponse, label: HealthLabel | null) {
  if (!label || label === item.label || item.subCategoryId == null) return
  await apply(item, () => unwrap(api.PUT('/api/health-labels/{subCategoryId}', {
    params: { path: { subCategoryId: item.subCategoryId! } },
    body: { label },
  })))
}

async function reset(item: HealthLabelResponse) {
  await apply(item, () => unwrap(api.DELETE('/api/health-labels/{subCategoryId}', {
    params: { path: { subCategoryId: item.subCategoryId! } },
  })))
}

async function apply(item: HealthLabelResponse, call: () => Promise<HealthLabelResponse>) {
  error.value = null
  saving.value = item.subCategoryId ?? null
  try {
    const updated = await call()
    Object.assign(item, updated)
    emit('saved')
  } catch {
    error.value = `Couldn't save the label for ${item.subCategory}. Try again.`
  } finally {
    saving.value = null
  }
}
</script>

<template>
  <v-dialog v-model="open" max-width="560" scrollable>
    <v-card data-test="health-labels-dialog">
      <v-card-item title="What counts as healthy">
        <template #subtitle>Transactions follow the label of the sub-category they're filed under.</template>
      </v-card-item>
      <v-card-text>
        <v-alert v-if="error" type="error" variant="tonal" density="compact" class="mb-3">{{ error }}</v-alert>
        <AsyncView :data="labels.data.value" :error="labels.error.value" :loading="labels.loading.value" compact @retry="labels.run">
          <template #default="{ data }">
            <div v-for="group in byCategory(data)" :key="group.category" class="mb-4">
              <div class="text-title-small mb-1">{{ group.category }}</div>
              <div v-for="item in group.items" :key="item.subCategoryId" class="d-flex align-center ga-2 py-1" :data-test="`label-${group.category}-${item.subCategory}`">
                <span class="flex-grow-1 text-body-medium">{{ item.subCategory }}</span>
                <v-btn
                  v-if="item.custom"
                  :icon="mdiRestore"
                  size="x-small"
                  variant="text"
                  :aria-label="`Back to the default for ${item.subCategory}`"
                  :data-test="`reset-${group.category}-${item.subCategory}`"
                  @click="reset(item)"
                />
                <v-btn-toggle
                  :model-value="item.label"
                  mandatory
                  density="compact"
                  variant="outlined"
                  divided
                  :disabled="saving === item.subCategoryId"
                  :aria-label="`Label for ${item.subCategory}`"
                  @update:model-value="(v: HealthLabel) => save(item, v)"
                >
                  <v-btn
                    v-for="l in LABELS"
                    :key="l.value"
                    :value="l.value"
                    size="small"
                    :color="l.color === 'medium-emphasis' ? undefined : l.color"
                    :data-test="`set-${group.category}-${item.subCategory}-${l.value}`"
                  >
                    {{ l.label }}
                  </v-btn>
                </v-btn-toggle>
              </div>
            </div>
          </template>
        </AsyncView>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn data-test="health-labels-close" @click="open = false">Done</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
