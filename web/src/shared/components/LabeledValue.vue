<script setup lang="ts">
/** A small caption over a value: <LabeledValue label="Target date" :value="formatDate(d)" />. */
defineProps<{ label: string; value?: string | number | null; valueTest?: string }>()
</script>

<template>
  <div>
    <div class="text-body-small text-medium-emphasis">{{ label }}</div>
    <div :data-test="valueTest"><slot>{{ value ?? '—' }}</slot></div>
  </div>
</template>
