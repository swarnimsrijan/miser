<script setup lang="ts">
import { computed } from 'vue'
import { useTheme } from 'vuetify'
import { Line } from 'vue-chartjs'
import {
  CategoryScale,
  Chart as ChartJS,
  Filler,
  Legend,
  LineController,
  LineElement,
  LinearScale,
  PointElement,
  Tooltip,
  type ChartData,
  type ChartOptions,
} from 'chart.js'
import { formatCompactINR } from '@/shared/utils/format'
import type { ChartSeries } from '../planner'

ChartJS.register(LineController, LineElement, PointElement, LinearScale, CategoryScale, Tooltip, Legend, Filler)

/** Baseline vs scenario cumulative savings. */
const props = defineProps<{ series: ChartSeries }>()

const theme = useTheme()
const colors = computed(() => {
  const c = theme.current.value.colors as Record<string, unknown>
  const pick = (name: string, fallback: string) => (typeof c[name] === 'string' ? (c[name] as string) : fallback)
  return { primary: pick('primary', '#2E7D5B'), secondary: pick('secondary', '#4F6B8A'), text: pick('on-surface', '#1B1F1C') }
})

const data = computed<ChartData<'line'>>(() => ({
  labels: props.series.labels,
  datasets: props.series.datasets.map((d) => {
    const scenario = d.label === 'Scenario'
    const hasScenario = props.series.datasets.length > 1
    return {
      label: d.label,
      data: d.data,
      borderColor: scenario ? colors.value.primary : colors.value.secondary,
      backgroundColor: scenario ? `${colors.value.primary}22` : colors.value.secondary,
      borderWidth: scenario ? 3 : 2,
      borderDash: !scenario && hasScenario ? [6, 4] : [],
      fill: scenario,
      pointRadius: 0,
      tension: 0.2,
    }
  }),
}))

const options = computed<ChartOptions<'line'>>(() => ({
  responsive: true,
  maintainAspectRatio: false,
  interaction: { mode: 'index', intersect: false },
  plugins: {
    legend: { position: 'bottom', labels: { color: colors.value.text } },
    tooltip: { callbacks: { label: (ctx) => `${ctx.dataset.label}: ${formatCompactINR(ctx.parsed.y)}` } },
  },
  scales: {
    x: { grid: { display: false }, ticks: { color: colors.value.text, maxRotation: 0, autoSkip: true } },
    y: { ticks: { color: colors.value.text, callback: (v) => formatCompactINR(Number(v)) } },
  },
}))
</script>

<template>
  <div style="position: relative; height: 260px" role="img" aria-label="Cumulative savings: baseline vs scenario">
    <Line :data="data" :options="options" />
  </div>
</template>
