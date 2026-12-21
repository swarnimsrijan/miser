<script setup lang="ts">
/** v-model'd confirm dialog: <ConfirmDialog v-model="open" title=".." @confirm="..." /> */
withDefaults(
  defineProps<{ title: string; message?: string; confirmLabel?: string; destructive?: boolean; busy?: boolean }>(),
  { message: '', confirmLabel: 'Delete', destructive: true, busy: false },
)
const open = defineModel<boolean>({ required: true })
defineEmits<{ confirm: [] }>()
</script>

<template>
  <v-dialog v-model="open" max-width="440">
    <v-card :title="title">
      <v-card-text v-if="message">{{ message }}</v-card-text>
      <slot />
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" :disabled="busy" @click="open = false">Cancel</v-btn>
        <v-btn :color="destructive ? 'error' : 'primary'" variant="flat" :loading="busy" @click="$emit('confirm')">
          {{ confirmLabel }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
