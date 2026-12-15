<script setup lang="ts">
defineProps<{ title: string; subtitle?: string }>()
</script>

<template>
  <div class="d-flex align-center flex-wrap ga-2 mb-4">
    <div class="flex-grow-1">
      <h1 class="text-headline-small font-weight-medium">{{ title }}</h1>
      <p v-if="subtitle" class="text-medium-emphasis text-body-medium mb-0">{{ subtitle }}</p>
    </div>
    <slot name="actions" />
  </div>
</template>
