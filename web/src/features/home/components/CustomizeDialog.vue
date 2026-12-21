<script setup lang="ts">
import { HOME_SECTIONS, type HomeSection } from '../useHomeSections'

/** Show or hide Home sections; saved on this device. */
const open = defineModel<boolean>({ required: true })
defineProps<{ visible: (id: HomeSection) => boolean }>()
defineEmits<{ toggle: [id: HomeSection, show: boolean]; reset: [] }>()
</script>

<template>
  <v-dialog v-model="open" max-width="420">
    <v-card title="Customize Home" subtitle="Choose what you see. Saved on this device." data-test="customize-dialog">
      <v-card-text class="pt-2">
        <v-switch
          v-for="s in HOME_SECTIONS"
          :key="s.id"
          :model-value="visible(s.id)"
          :label="s.label"
          color="primary"
          density="compact"
          hide-details
          inset
          :data-test="`toggle-${s.id}`"
          @update:model-value="(v: boolean | null) => $emit('toggle', s.id, !!v)"
        />
      </v-card-text>
      <v-card-actions>
        <v-btn variant="text" data-test="customize-reset" @click="$emit('reset')">Show all</v-btn>
        <v-spacer />
        <v-btn color="primary" variant="flat" @click="open = false">Done</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
