<script setup lang="ts">
import { ref } from 'vue'
import { mdiFlagOutline, mdiPlus } from '@mdi/js'
import { useApi, unwrap } from '@/core/api/client'
import { useAsync } from '@/shared/composables/useAsync'
import { useConfirm } from '@/shared/composables/useAction'
import AsyncView from '@/shared/components/AsyncView.vue'
import ConfirmDialog from '@/shared/components/ConfirmDialog.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import PageHeader from '@/shared/components/PageHeader.vue'
import ContributionDialog from './components/ContributionDialog.vue'
import GoalCard from './components/GoalCard.vue'
import GoalEditorDialog from './components/GoalEditorDialog.vue'
import { sortByPriority, type Goal } from './goals'

const api = useApi()
const goals = useAsync(async () => sortByPriority(await unwrap(api.GET('/api/goals'))))
const reload = () => void goals.run()

const editorOpen = ref(false)
const editing = ref<Goal | null>(null)
function openEditor(goal: Goal | null = null) {
  editing.value = goal
  editorOpen.value = true
}

const contributeOpen = ref(false)
const contributing = ref<Goal | null>(null)
function openContribute(goal: Goal) {
  contributing.value = goal
  contributeOpen.value = true
}

const remove = useConfirm<Goal>()
async function confirmDelete() {
  const ok = await remove.confirm((g) => unwrap(api.DELETE('/api/goals/{id}', { params: { path: { id: g.id! } } })))
  if (ok) reload()
}
</script>

<template>
  <PageHeader title="Goals" subtitle="Savings targets and progress">
    <template #actions>
      <v-btn color="primary" :prepend-icon="mdiPlus" data-test="add-goal" @click="openEditor()">New goal</v-btn>
    </template>
  </PageHeader>

  <AsyncView :data="goals.data.value" :error="goals.error.value" :loading="goals.loading.value" @retry="reload">
    <template #default="{ data }">
      <EmptyState
        v-if="data.length === 0"
        :icon="mdiFlagOutline"
        title="No goals yet"
        text="Create a savings goal (emergency fund, trip, gadget…) to track progress."
      />
      <v-row v-else>
        <v-col v-for="g in data" :key="g.id" cols="12" md="6">
          <GoalCard :goal="g" @edit="openEditor(g)" @delete="remove.ask(g)" @contribute="openContribute(g)" />
        </v-col>
      </v-row>
    </template>
  </AsyncView>

  <GoalEditorDialog v-model="editorOpen" :goal="editing" @saved="reload" />
  <ContributionDialog v-model="contributeOpen" :goal="contributing" @saved="reload" />
  <ConfirmDialog
    v-model="remove.open.value"
    title="Delete goal?"
    :message="`Delete &quot;${remove.target.value?.name ?? 'this goal'}&quot; and its contribution history?`"
    :busy="remove.busy.value"
    :error="remove.error.value"
    @confirm="confirmDelete"
  />
</template>
