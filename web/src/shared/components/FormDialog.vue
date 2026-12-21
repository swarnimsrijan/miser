<script setup lang="ts">
/**
 * A dialog with a form body, an error line and Cancel / submit buttons:
 *   <FormDialog v-model="open" title="New goal" :busy="save.busy.value" :error="save.error.value" @submit="submit">
 *     ...fields...
 *   </FormDialog>
 */
withDefaults(
  defineProps<{
    title: string
    maxWidth?: number | string
    busy?: boolean
    /** Disables the submit button (e.g. the form is invalid). */
    disabled?: boolean
    submitLabel?: string
    error?: string | null
    /** data-test for the submit button. */
    submitTest?: string
  }>(),
  { maxWidth: 440, busy: false, disabled: false, submitLabel: 'Save', error: null, submitTest: undefined },
)
const open = defineModel<boolean>({ required: true })
defineEmits<{ submit: [] }>()
</script>

<template>
  <v-dialog v-model="open" :max-width="maxWidth">
    <v-card :title="title">
      <v-card-text>
        <slot />
        <div v-if="error" class="text-error mt-2" role="alert">{{ error }}</div>
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn variant="text" :disabled="busy" @click="open = false">Cancel</v-btn>
        <v-btn color="primary" variant="flat" :loading="busy" :disabled="disabled" :data-test="submitTest" @click="$emit('submit')">
          {{ submitLabel }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
