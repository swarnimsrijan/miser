import type { MiserClient } from '@/core/api/client'
import { unwrap } from '@/core/api/client'
import { ApiError, toApiError } from '@/core/api/errors'
import type { components } from '@/core/api/schema'

export type Statement = components['schemas']['StatementResponse']

export interface UploadTarget {
  accountId?: number
  creditCardId?: number
}

/**
 * POST /api/statements/upload as multipart/form-data. The password, when given,
 * is a form field only: never in the URL (the backend rejects that, and query
 * strings end up in access logs). Nothing here is logged.
 */
export function uploadStatement(api: MiserClient, file: File, target: UploadTarget, password?: string): Promise<Statement> {
  return unwrap(
    api.POST('/api/statements/upload', {
      // The typed body says `file: string` (OpenAPI "binary"); the serializer below sends the real File.
      body: { file: file as unknown as string, ...target, ...(password ? { password } : {}) },
      bodySerializer: () => {
        const form = new FormData()
        form.append('file', file, file.name)
        if (target.accountId != null) form.append('accountId', String(target.accountId))
        if (target.creditCardId != null) form.append('creditCardId', String(target.creditCardId))
        if (password) form.append('password', password)
        return form
      },
    }),
  )
}

/** Asks the user for the statement password; resolves null on cancel. */
export type PasswordPrompt = (incorrect: boolean) => Promise<string | null>

export function isPasswordError(e: unknown): e is ApiError {
  return e instanceof ApiError && e.status === 422 && (e.code === 'PASSWORD_REQUIRED' || e.code === 'PASSWORD_INCORRECT')
}

/**
 * Uploads; whenever the server answers PASSWORD_REQUIRED or PASSWORD_INCORRECT,
 * asks for the password and retries with it. Resolves null if the user cancels.
 */
export async function uploadWithPasswordRetry(
  api: MiserClient,
  file: File,
  target: UploadTarget,
  prompt: PasswordPrompt,
  maxAttempts = 5,
): Promise<Statement | null> {
  let password: string | undefined
  for (let attempt = 1; ; attempt++) {
    try {
      return await uploadStatement(api, file, target, password)
    } catch (e) {
      if (!isPasswordError(e)) throw toApiError(e)
      if (attempt >= maxAttempts) throw e
      // "Required" after we already sent one also means it was wrong.
      const next = await prompt(e.code === 'PASSWORD_INCORRECT' || password !== undefined)
      if (next === null) return null
      password = next
    }
  }
}
