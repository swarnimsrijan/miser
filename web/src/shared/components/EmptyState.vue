<script setup lang="ts">
defineProps<{ icon?: string; title: string; text?: string }>()
</script>

<template>
  <div class="text-center py-8 text-medium-emphasis">
    <v-icon :icon="icon ?? '$info'" size="40" class="mb-2" />
    <div class="text-title-medium">{{ title }}</div>
    <div v-if="text" class="text-body-medium mb-3">{{ text }}</div>
    <slot />
  </div>
</template>
