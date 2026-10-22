import axios, { AxiosError } from 'axios'

const TOKEN_KEY = 'rythm.accessToken'

/** Reads and writes the signed-in user's access token in localStorage. */
export const tokenStorage = {
  get: (): string | null => localStorage.getItem(TOKEN_KEY),
  set: (token: string): void => localStorage.setItem(TOKEN_KEY, token),
  clear: (): void => localStorage.removeItem(TOKEN_KEY),
}

/** Name of the browser event fired when the server rejects our token. */
export const SESSION_EXPIRED_EVENT = 'rythm:session-expired'

const client = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api',
  timeout: 20000,
  headers: { 'Content-Type': 'application/json' },
})

// Attach the access token (if any) to every request, except signing in and signing up.
// An old token on those requests would make the server refuse them with 401.
client.interceptors.request.use((config) => {
  const token = tokenStorage.get()
  const isSignInOrSignUp = config.url?.startsWith('/auth/') ?? false
  if (token && !isSignInOrSignUp) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// If the token has expired, forget it and tell the app the user is signed out.
client.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    if (error.response?.status === 401 && tokenStorage.get()) {
      tokenStorage.clear()
      window.dispatchEvent(new Event(SESSION_EXPIRED_EVENT))
    }
    return Promise.reject(error)
  },
)

export default client
