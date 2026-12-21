<script setup lang="ts">
import { computed } from 'vue'
import { Doughnut } from 'vue-chartjs'
import { ArcElement, Chart, Tooltip, type ChartData, type ChartOptions } from 'chart.js'
import { formatINR } from '@/shared/utils/format'
import type { CategorySlice } from '../dashboard'

Chart.register(ArcElement, Tooltip)

/** A spend donut. Clicking a slice emits its label so the parent can drill into it. */
const props = defineProps<{ slices: CategorySlice[]; colors: string[]; label?: string }>()
const emit = defineEmits<{ select: [category: string] }>()

const data = computed<ChartData<'doughnut'>>(() => ({
  labels: props.slices.map((s) => s.category),
  datasets: [
    {
      data: props.slices.map((s) => s.totalSpent),
      backgroundColor: props.slices.map((_, i) => props.colors[i % props.colors.length] ?? '#888'),
      borderWidth: 0,
    },
  ],
}))

const options: ChartOptions<'doughnut'> = {
  responsive: true,
  maintainAspectRatio: false,
  cutout: '62%',
  onClick: (_e, elements) => {
    const slice = props.slices[elements[0]?.index ?? -1]
    if (slice) emit('select', slice.category)
  },
  onHover: (e, elements) => {
    const target = e.native?.target as HTMLElement | undefined
    if (target) target.style.cursor = elements.length ? 'pointer' : 'default'
  },
  plugins: {
    legend: { display: false },
    tooltip: { callbacks: { label: (ctx) => `${ctx.label}: ${formatINR(Number(ctx.raw), { whole: true })}` } },
  },
}
</script>

<template>
  <div style="height: 180px" role="img" :aria-label="label ?? 'Spend by category'">
    <Doughnut :data="data" :options="options" />
  </div>
</template>
