<script setup lang="ts">
import { computed } from 'vue'
import { useTheme } from 'vuetify'
import { Bar } from 'vue-chartjs'
import { BarElement, CategoryScale, Chart, Legend, LinearScale, Tooltip, type ChartData, type ChartOptions } from 'chart.js'
import { formatCompactINR, formatINR, formatMonth } from '@/shared/utils/format'
import type { MonthlyFlow } from '../dashboard'

Chart.register(BarElement, CategoryScale, LinearScale, Tooltip, Legend)

/** Clicking a month selects it (yyyy-MM). */
const props = defineProps<{ months: MonthlyFlow[]; selected?: string }>()
const emit = defineEmits<{ select: [month: string] }>()
const fade = (hex: string, on: boolean) => (on ? hex : `${hex}55`)
const theme = useTheme()

const data = computed<ChartData<'bar'>>(() => {
  const colors = theme.current.value.colors
  const css = (c: unknown, fallback: string) => (typeof c === 'string' ? c : fallback)
  return {
    labels: props.months.map((m) => formatMonth(m.month)),
    datasets: [
      { label: 'Income', data: props.months.map((m) => Number(m.income ?? 0)), backgroundColor: props.months.map((m) => fade(css(colors.success, '#2E7D32'), !props.selected || m.month === props.selected)), borderRadius: 2 },
      { label: 'Expense', data: props.months.map((m) => Number(m.expense ?? 0)), backgroundColor: props.months.map((m) => fade(css(colors.error, '#C62828'), !props.selected || m.month === props.selected)), borderRadius: 2 },
    ],
  }
})

const options = computed<ChartOptions<'bar'>>(() => {
  const text = theme.current.value.dark ? '#C8CCC9' : '#5F6461'
  const grid = theme.current.value.dark ? 'rgba(255,255,255,0.08)' : 'rgba(0,0,0,0.08)'
  return {
    responsive: true,
    maintainAspectRatio: false,
    // Anywhere in a month's column counts, not only on a bar.
    interaction: { mode: 'index', intersect: false },
    onClick: (_e, elements) => {
      const month = props.months[elements[0]?.index ?? -1]?.month
      if (month) emit('select', month)
    },
    onHover: (e, elements) => {
      const target = e.native?.target as HTMLElement | undefined
      if (target) target.style.cursor = elements.length ? 'pointer' : 'default'
    },
    plugins: {
      legend: { position: 'bottom', labels: { color: text, boxWidth: 10 } },
      tooltip: { callbacks: { label: (ctx) => `${ctx.dataset.label}: ${formatINR(Number(ctx.raw), { whole: true })}` } },
    },
    scales: {
      x: { grid: { display: false }, ticks: { color: text } },
      y: { beginAtZero: true, grid: { color: grid }, ticks: { color: text, callback: (v) => formatCompactINR(Number(v)) } },
    },
  }
})
</script>

<template>
  <div style="height: 280px" role="img" aria-label="Income and expense by month">
    <Bar :data="data" :options="options" />
  </div>
</template>
