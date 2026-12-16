<script setup lang="ts">
import PageHeader from './PageHeader.vue'
import EmptyState from './EmptyState.vue'
defineProps<{ title: string }>()
</script>

<template>
  <PageHeader :title="title" />
  <EmptyState title="Coming soon" text="This screen is being moved to the new web app." />
</template>
