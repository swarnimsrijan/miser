<script setup lang="ts">
defineProps<{ label: string; value: string; color?: string; caption?: string }>()
</script>

<template>
  <v-card class="h-100" variant="flat" border>
    <v-card-text>
      <div class="text-label-large text-medium-emphasis">{{ label }}</div>
      <div class="text-headline-small font-weight-medium mt-1 text-truncate" :class="color ? `text-${color}` : undefined" data-test="stat-value">{{ value }}</div>
      <div v-if="caption" class="text-body-small text-medium-emphasis mt-1">{{ caption }}</div>
    </v-card-text>
  </v-card>
</template>
