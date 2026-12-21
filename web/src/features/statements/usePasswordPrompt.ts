import { ref } from 'vue'

/**
 * Asks for a statement password from inside an async upload flow: `ask()`
 * opens <PasswordDialog> and resolves with what the user typed, or null if
 * they cancelled. The password only passes through; nothing stores or logs it.
 */
export function usePasswordPrompt() {
  const prompt = ref<{ incorrect: boolean } | null>(null)
  let resolve: ((password: string | null) => void) | null = null

  function ask(incorrect: boolean): Promise<string | null> {
    resolve?.(null)
    return new Promise((r) => {
      resolve = r
      prompt.value = { incorrect }
    })
  }

  function answer(password: string | null) {
    prompt.value = null
    resolve?.(password)
    resolve = null
  }

  return { prompt, ask, answer }
}
