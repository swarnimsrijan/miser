<script setup lang="ts">
import { computed } from 'vue'
import { useTheme } from 'vuetify'
import { Bar } from 'vue-chartjs'
import { BarElement, CategoryScale, Chart, Legend, LinearScale, Tooltip, type ChartData, type ChartOptions } from 'chart.js'
import { formatCompactINR, formatINR } from '@/shared/utils/format'

Chart.register(BarElement, CategoryScale, LinearScale, Tooltip, Legend)

export interface BarPoint {
  label: string
  spent: number
  income?: number
}

/**
 * Spend per period as bars, with income beside it when given. The last bar can
 * be marked as "so far" (a period still running) and is drawn lighter.
 */
const props = withDefaults(defineProps<{ points: BarPoint[]; height?: number; lastIsPartial?: boolean; label: string }>(), {
  height: 160,
  lastIsPartial: false,
})
const theme = useTheme()
const css = (c: unknown, fallback: string) => (typeof c === 'string' ? c : fallback)
const withIncome = computed(() => props.points.some((p) => p.income != null && p.income > 0))

const data = computed<ChartData<'bar'>>(() => {
  const colors = theme.current.value.colors
  const spend = css(colors.error, '#C62828')
  const last = props.points.length - 1
  const shade = (hex: string) => props.points.map((_, i) => (props.lastIsPartial && i === last ? `${hex}88` : hex))
  return {
    labels: props.points.map((p) => p.label),
    datasets: [
      ...(withIncome.value
        ? [{ label: 'Money in', data: props.points.map((p) => p.income ?? 0), backgroundColor: shade(css(colors.success, '#2E7D32')), borderRadius: 2 }]
        : []),
      { label: 'Spent', data: props.points.map((p) => p.spent), backgroundColor: shade(spend), borderRadius: 2 },
    ],
  }
})

const options = computed<ChartOptions<'bar'>>(() => {
  const text = theme.current.value.dark ? '#C8CCC9' : '#5F6461'
  const grid = theme.current.value.dark ? 'rgba(255,255,255,0.08)' : 'rgba(0,0,0,0.08)'
  return {
    responsive: true,
    maintainAspectRatio: false,
    interaction: { mode: 'index', intersect: false },
    plugins: {
      legend: { display: withIncome.value, position: 'bottom', labels: { color: text, boxWidth: 10 } },
      tooltip: { callbacks: { label: (ctx) => `${ctx.dataset.label}: ${formatINR(Number(ctx.raw), { whole: true })}` } },
    },
    scales: {
      x: { grid: { display: false }, ticks: { color: text, maxRotation: 0, autoSkip: true } },
      y: { beginAtZero: true, grid: { color: grid }, ticks: { color: text, callback: (v) => formatCompactINR(Number(v)) } },
    },
  }
})
</script>

<template>
  <div :style="{ height: `${height}px` }" role="img" :aria-label="label">
    <Bar :data="data" :options="options" />
  </div>
</template>
