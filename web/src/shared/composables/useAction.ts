import { ref, shallowRef, type Ref, type ShallowRef } from 'vue'
import { toApiError } from '@/core/api/errors'

export interface Action {
  busy: Ref<boolean>
  /** The last failure's user-facing message. */
  error: Ref<string | null>
  /** Runs [fn] with busy/error handling; true if it succeeded. */
  run: (fn: () => Promise<unknown>) => Promise<boolean>
  reset: () => void
}

/**
 * Busy flag and error message for a user action (save, delete, upload):
 *   const save = useAction()
 *   if (await save.run(() => unwrap(api.POST(...)))) open.value = false
 */
export function useAction(): Action {
  const busy = ref(false)
  const error = ref<string | null>(null)
  async function run(fn: () => Promise<unknown>): Promise<boolean> {
    busy.value = true
    error.value = null
    try {
      await fn()
      return true
    } catch (e) {
      error.value = toApiError(e).message
      return false
    } finally {
      busy.value = false
    }
  }
  return { busy, error, run, reset: () => (error.value = null) }
}

export interface Confirm<T> {
  open: Ref<boolean>
  target: ShallowRef<T | null>
  busy: Ref<boolean>
  error: Ref<string | null>
  /** Opens the dialog for [item]. */
  ask: (item: T) => void
  /** Runs [fn] on the target; closes the dialog on success, keeps it open with the error otherwise. */
  confirm: (fn: (item: T) => Promise<unknown>) => Promise<boolean>
}

/** State for a "Delete X?" confirmation: pairs with <ConfirmDialog>. */
export function useConfirm<T>(): Confirm<T> {
  const open = ref(false)
  const target = shallowRef<T | null>(null)
  const action = useAction()
  function ask(item: T) {
    target.value = item
    action.reset()
    open.value = true
  }
  async function confirm(fn: (item: T) => Promise<unknown>) {
    const item = target.value
    if (item === null) return false
    const ok = await action.run(() => fn(item))
    if (ok) open.value = false
    return ok
  }
  return { open, target, busy: action.busy, error: action.error, ask, confirm }
}
