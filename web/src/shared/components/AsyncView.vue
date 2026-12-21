<script setup lang="ts" generic="T">
import type { ApiError } from '@/core/api/errors'

/** Loading spinner, error with Retry, or the default slot with the data. */
defineProps<{
  data: T | undefined
  error: ApiError | null
  loading: boolean
  compact?: boolean
}>()
defineEmits<{ retry: [] }>()
</script>

<template>
  <div v-if="error" class="d-flex align-center flex-wrap ga-2" :class="compact ? 'py-2' : 'py-6 justify-center'" role="alert">
    <v-icon icon="$error" color="error" />
    <span>{{ error.message }}</span>
    <v-btn variant="text" color="primary" @click="$emit('retry')">Retry</v-btn>
  </div>
  <div v-else-if="loading && data === undefined" class="d-flex justify-center" :class="compact ? 'py-2' : 'py-8'">
    <v-progress-circular indeterminate color="primary" :size="compact ? 24 : 40" aria-label="Loading" />
  </div>
  <slot v-else-if="data !== undefined" :data="data as T" />
</template>
