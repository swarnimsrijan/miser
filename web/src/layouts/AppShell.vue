<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useDisplay } from 'vuetify'
import { destinations, moreDestination } from '@/router/destinations'

// Navigation rail on wide screens, bottom bar (+ More) on phones.
const { mdAndUp } = useDisplay()
const route = useRoute()
const bottomItems = computed(() => [...destinations.filter((d) => d.primary), moreDestination])
const isActive = (path: string) => (path === '/' ? route.path === '/' : route.path.startsWith(path))
const bottomValue = computed(() => {
  const match = bottomItems.value.find((d) => d.path !== '/more' && isActive(d.path))
  return match?.path ?? (route.path === '/' ? '/' : '/more')
})
</script>

<template>
  <v-navigation-drawer v-if="mdAndUp" permanent rail expand-on-hover aria-label="Main navigation">
    <v-list-item title="Miser" class="py-3">
      <template #prepend><v-avatar color="primary" size="32" class="font-weight-bold">₹</v-avatar></template>
    </v-list-item>
    <v-divider />
    <v-list nav density="compact">
      <v-list-item
        v-for="d in destinations"
        :key="d.path"
        :to="d.path"
        :prepend-icon="d.icon"
        :title="d.label"
        :active="isActive(d.path)"
        color="primary"
      />
    </v-list>
  </v-navigation-drawer>

  <v-main>
    <v-container class="py-6" style="max-width: 1200px">
      <router-view />
    </v-container>
  </v-main>

  <v-bottom-navigation v-if="!mdAndUp" :model-value="bottomValue" grow color="primary" aria-label="Main navigation">
    <v-btn v-for="d in bottomItems" :key="d.path" :value="d.path" :to="d.path">
      <v-icon :icon="d.icon" />
      <span>{{ d.label }}</span>
    </v-btn>
  </v-bottom-navigation>
</template>
