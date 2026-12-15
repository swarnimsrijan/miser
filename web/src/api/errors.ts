/** The backend's error body: `{status, message}` plus an optional `code`. */
export class ApiError extends Error {
  constructor(
    message: string,
    readonly status?: number,
    readonly code?: string,
  ) {
    super(message)
    this.name = 'ApiError'
  }

  get isUnauthorized() {
    return this.status === 401
  }
}

const FALLBACK: Record<number, string> = {
  400: 'The request was invalid.',
  401: 'Please sign in again.',
  403: 'You do not have access to this.',
  404: 'Not found.',
  409: 'That already exists.',
  413: 'The file is too large.',
  422: 'The data could not be processed.',
  426: 'Please update the app.',
  429: 'Too many requests. Please wait a moment.',
}

/** Builds an ApiError from a failed response and its parsed JSON body (if any). */
export function apiErrorFrom(status: number, body: unknown): ApiError {
  const data = (body && typeof body === 'object' ? body : {}) as { message?: unknown; code?: unknown }
  const message =
    typeof data.message === 'string' && data.message
      ? data.message
      : (FALLBACK[status] ?? (status >= 500 ? 'The server had a problem. Please try again.' : 'Something went wrong.'))
  return new ApiError(message, status, typeof data.code === 'string' ? data.code : undefined)
}

/** Any thrown value → ApiError with a user-facing message. */
export function toApiError(error: unknown): ApiError {
  if (error instanceof ApiError) return error
  if (error instanceof TypeError) return new ApiError('Cannot reach the Miser server. Is it running?')
  return new ApiError('Something went wrong.')
}
