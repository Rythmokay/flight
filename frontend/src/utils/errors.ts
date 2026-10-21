import { isAxiosError } from 'axios'
import type { ApiErrorBody } from '../types/common'

/** A friendly version of any error, ready to show on screen. */
export interface ParsedError {
  message: string
  code?: string
  status?: number
  /** Messages for individual form fields, keyed by field name. */
  fieldErrors: Record<string, string>
}

/** Turns an error from an API call into a message we can show the customer. */
export function parseApiError(error: unknown, fallback = 'Something went wrong. Please try again.'): ParsedError {
  if (!isAxiosError<ApiErrorBody>(error) || !error.response) {
    return { message: 'We could not reach our servers. Check your connection and try again.', fieldErrors: {} }
  }
  const body = error.response.data
  return {
    message: body?.message || fallback,
    code: body?.code,
    status: error.response.status,
    fieldErrors: body?.fieldErrors || {},
  }
}
