import { ApiError } from '@/core/api/errors'
import { useAction, useConfirm } from '@/shared/composables/useAction'

describe('useAction', () => {
  it('tracks busy and returns true on success', async () => {
    const a = useAction()
    let resolve!: () => void
    const p = a.run(() => new Promise<void>((r) => (resolve = r)))
    expect(a.busy.value).toBe(true)
    resolve()
    expect(await p).toBe(true)
    expect(a.busy.value).toBe(false)
    expect(a.error.value).toBeNull()
  })

  it('keeps the API error message on failure and clears it on the next run', async () => {
    const a = useAction()
    expect(await a.run(() => Promise.reject(new ApiError('Already exists', 409)))).toBe(false)
    expect(a.error.value).toBe('Already exists')
    expect(a.busy.value).toBe(false)
    await a.run(async () => {})
    expect(a.error.value).toBeNull()
  })
})

describe('useConfirm', () => {
  it('opens for an item, closes on success', async () => {
    const c = useConfirm<{ id: number }>()
    c.ask({ id: 7 })
    expect(c.open.value).toBe(true)
    const seen: number[] = []
    expect(await c.confirm(async (item) => void seen.push(item.id))).toBe(true)
    expect(seen).toEqual([7])
    expect(c.open.value).toBe(false)
  })

  it('stays open with the error on failure, and does nothing without a target', async () => {
    const c = useConfirm<string>()
    expect(await c.confirm(async () => {})).toBe(false)
    c.ask('x')
    expect(await c.confirm(() => Promise.reject(new ApiError('Server error', 500)))).toBe(false)
    expect(c.open.value).toBe(true)
    expect(c.error.value).toBe('Server error')
    c.ask('y')
    expect(c.error.value).toBeNull()
  })
})
