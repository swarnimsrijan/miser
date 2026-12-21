<script setup lang="ts">
import PageHeader from '@/shared/components/PageHeader.vue'
import { destinations } from '@/app/navigation'
const others = destinations.filter((d) => !d.primary)
</script>

<template>
  <PageHeader title="More" />
  <v-card>
    <v-list>
      <v-list-item v-for="d in others" :key="d.path" :to="d.path" :prepend-icon="d.icon" :title="d.label" append-icon="$next" />
    </v-list>
  </v-card>
</template>
