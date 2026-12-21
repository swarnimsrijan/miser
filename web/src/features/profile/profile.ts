/** Data export and account deletion, kept out of the view so they're easy to test. */
import { unwrap, type MiserClient } from '@/core/api/client'
import { ApiError } from '@/core/api/errors'
import { isoDate } from '@/shared/utils/format'

/** The word the user must type to confirm deletion (exact match). */
export const DELETE_CONFIRMATION_WORD = 'DELETE'

const SAFE_ZIP_NAME = /^[\w.-]+\.zip$/

/**
 * The server's file name from Content-Disposition, but only a plain `name.zip`
 * (no paths or odd characters); otherwise `miser-export-<yyyy-MM-dd>.zip`.
 */
export function exportFileName(disposition: string | null | undefined, now = new Date()): string {
  const name = /filename="?([^";]+)"?/.exec(disposition ?? '')?.[1]
  return name && SAFE_ZIP_NAME.test(name) ? name : `miser-export-${isoDate(now)}.zip`
}

export type SaveBlob = (fileName: string, blob: Blob) => void

/** Browser download through a temporary object URL. */
export function saveBlob(fileName: string, blob: Blob): void {
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = fileName
  a.rel = 'noopener'
  document.body.appendChild(a)
  try {
    a.click()
  } finally {
    a.remove()
    // Give the browser a moment to start the download before releasing the bytes.
    setTimeout(() => URL.revokeObjectURL(url), 0)
  }
}

/** GET /api/me/export as a ZIP and hand it to `save`. Returns the file name used. Throws ApiError. */
export async function exportData(api: MiserClient, includeFiles: boolean, save: SaveBlob = saveBlob, now = new Date()): Promise<string> {
  let response: Response | undefined
  const blob = await unwrap(
    api.GET('/api/me/export', { params: { query: { includeFiles } }, parseAs: 'blob' }).then((r) => {
      response = r.response
      return r
    }),
  )
  if (!blob || blob.size === 0) throw new ApiError('The export was empty. Please try again.')
  const fileName = exportFileName(response?.headers.get('Content-Disposition'), now)
  save(fileName, blob)
  return fileName
}

/**
 * DELETE /api/me: removes the data, files and the Keycloak identity. Throws
 * ApiError (e.g. 502 IDENTITY_DELETE_FAILED) and leaves the session alone on failure.
 */
export async function deleteAccount(api: MiserClient): Promise<void> {
  await unwrap(api.DELETE('/api/me'))
}
