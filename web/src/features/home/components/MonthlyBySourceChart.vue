<script setup lang="ts">
import { computed } from 'vue'
import { useTheme } from 'vuetify'
import { Bar } from 'vue-chartjs'
import { BarElement, CategoryScale, Chart, Legend, LinearScale, Tooltip, type ChartData, type ChartOptions } from 'chart.js'
import { formatCompactINR, formatINR, formatMonth } from '@/shared/utils/format'
import { useSourceColors } from '@/shared/composables/useSourceColors'
import { sourceLabel, type MonthlyBySource } from '../dashboard'

Chart.register(BarElement, CategoryScale, LinearScale, Tooltip, Legend)

/** Spend per month, stacked by account and card. Clicking a month selects it (yyyy-MM). */
const props = defineProps<{ data: MonthlyBySource; selected?: string }>()
const emit = defineEmits<{ select: [month: string] }>()
const fade = (hex: string, on: boolean) => (on ? hex : `${hex}55`)
// Each account and card keeps the colour it has on Accounts & cards.
const colors = useSourceColors()
const theme = useTheme()

const chart = computed<ChartData<'bar'>>(() => {
  const months = props.data.months ?? []
  const used = (props.data.sources ?? []).filter((s) => months.some((m) => m.sources?.some((p) => p.key === s.key)))
  return {
    labels: months.map((m) => formatMonth(m.month)),
    datasets: used.map((s) => ({
      label: sourceLabel(s),
      data: months.map((m) => Number(m.sources?.find((p) => p.key === s.key)?.spent ?? 0)),
      backgroundColor: months.map((m) => fade(colors.color(s.key), !props.selected || m.month === props.selected)),
      borderRadius: 2,
      stack: 'spend',
    })),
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
      const month = props.data.months?.[elements[0]?.index ?? -1]?.month
      if (month) emit('select', month)
    },
    onHover: (e, elements) => {
      const target = e.native?.target as HTMLElement | undefined
      if (target) target.style.cursor = elements.length ? 'pointer' : 'default'
    },
    plugins: {
      legend: { position: 'bottom', labels: { color: text, boxWidth: 10 } },
      tooltip: {
        mode: 'index',
        callbacks: {
          label: (ctx) => `${ctx.dataset.label}: ${formatINR(Number(ctx.raw), { whole: true })}`,
          footer: (items) => `Total: ${formatINR(items.reduce((s, i) => s + Number(i.raw), 0), { whole: true })}`,
        },
      },
    },
    scales: {
      x: { stacked: true, grid: { display: false }, ticks: { color: text } },
      y: { stacked: true, beginAtZero: true, grid: { color: grid }, ticks: { color: text, callback: (v) => formatCompactINR(Number(v)) } },
    },
  }
})
</script>

<template>
  <div style="height: 300px" role="img" aria-label="Spend per month by account and card">
    <Bar :data="chart" :options="options" />
  </div>
</template>
