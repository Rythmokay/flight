/** Extracts a customer-facing message and field errors from an API error. */
export function parseApiError(error, fallback = 'Something went wrong. Please try again.') {
  if (!error?.response) {
    return { message: 'We could not reach our servers. Check your connection and try again.', fieldErrors: {} }
  }
  const data = error.response.data || {}
  return {
    message: data.message || fallback,
    code: data.code,
    status: error.response.status,
    fieldErrors: data.fieldErrors || {},
  }
}
