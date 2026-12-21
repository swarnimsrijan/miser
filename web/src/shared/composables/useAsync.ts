import { ref, shallowRef, type Ref } from 'vue'
import { toApiError, type ApiError } from '@/core/api/errors'

export interface AsyncState<T> {
  data: Ref<T | undefined>
  error: Ref<ApiError | null>
  loading: Ref<boolean>
  run: () => Promise<void>
}

/**
 * Loads data with loading/error state; pairs with <AsyncView>.
 *   const accounts = useAsync(() => unwrap(api.GET('/api/accounts')))
 */
export function useAsync<T>(loader: () => Promise<T>, { immediate = true } = {}): AsyncState<T> {
  const data = shallowRef<T>()
  const error = ref<ApiError | null>(null)
  const loading = ref(false)
  let seq = 0

  async function run() {
    const mine = ++seq
    loading.value = true
    error.value = null
    try {
      const result = await loader()
      if (mine === seq) data.value = result
    } catch (e) {
      if (mine === seq) error.value = toApiError(e)
    } finally {
      if (mine === seq) loading.value = false
    }
  }

  if (immediate) void run()
  return { data, error, loading, run }
}
