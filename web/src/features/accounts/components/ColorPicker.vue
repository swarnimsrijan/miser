<script setup lang="ts">
import { mdiCheck } from '@mdi/js'
import { SOURCE_PALETTE, derivedColor } from '@/shared/composables/useSourceColors'

/** A row of colour swatches, plus "Automatic" to go back to the derived colour. */
const props = defineProps<{ sourceKey: string; label?: string }>()
const picked = defineModel<string | null>({ required: true })
const auto = () => derivedColor(props.sourceKey)
</script>

<template>
  <div class="mb-2">
    <div class="text-body-small text-medium-emphasis mb-2">{{ label ?? 'Colour' }}</div>
    <div class="d-flex flex-wrap ga-2 align-center">
      <button
        v-for="c in SOURCE_PALETTE"
        :key="c"
        type="button"
        class="swatch"
        :class="{ picked: picked === c }"
        :style="{ background: c }"
        :aria-label="`Use the colour ${c}`"
        :aria-pressed="picked === c"
        :data-test="`color-${c}`"
        @click="picked = c"
      >
        <v-icon v-if="picked === c" :icon="mdiCheck" size="14" color="white" />
      </button>
      <v-btn
        v-if="picked !== null"
        variant="text"
        size="small"
        data-test="color-auto"
        @click="picked = null"
      >
        Automatic
      </v-btn>
    </div>
    <div v-if="picked === null" class="d-flex align-center ga-2 mt-2 text-body-small text-medium-emphasis">
      <span class="swatch picked-none" :style="{ background: auto() }" />
      <span>Automatic — a colour picked for you</span>
    </div>
  </div>
</template>

<style scoped>
.swatch {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  border: 2px solid transparent;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.swatch.picked {
  border-color: rgb(var(--v-theme-on-surface));
}

.swatch.picked-none {
  cursor: default;
  width: 16px;
  height: 16px;
}
</style>
