import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { authApi } from '../api/authApi'
import { SESSION_EXPIRED_EVENT, tokenStorage } from '../api/client'
import { userApi } from '../api/userApi'
import type { AuthResponse, RegisterRequest, UserProfile } from '../types/user'

interface AuthContextValue {
  user: UserProfile | null
  /** True while we check a saved token on first load. */
  initialising: boolean
  isAuthenticated: boolean
  isAdmin: boolean
  login: (identifier: string, password: string) => Promise<UserProfile>
  register: (request: RegisterRequest) => Promise<UserProfile>
  logout: () => void
  setUser: (user: UserProfile) => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

/** Keeps track of the signed-in member for the whole app. */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserProfile | null>(null)
  const [initialising, setInitialising] = useState(Boolean(tokenStorage.get()))

  // If a token was saved from a previous visit, load the member's profile.
  useEffect(() => {
    if (!tokenStorage.get()) return
    userApi
      .me()
      .then(setUser)
      .catch(() => tokenStorage.clear())
      .finally(() => setInitialising(false))
  }, [])

  // The API client fires this event when the server says our token is no longer valid.
  useEffect(() => {
    const handleExpired = () => setUser(null)
    window.addEventListener(SESSION_EXPIRED_EVENT, handleExpired)
    return () => window.removeEventListener(SESSION_EXPIRED_EVENT, handleExpired)
  }, [])

  const startSession = useCallback((auth: AuthResponse) => {
    tokenStorage.set(auth.accessToken)
    setUser(auth.user)
    return auth.user
  }, [])

  const login = useCallback(
    async (identifier: string, password: string) => startSession(await authApi.login(identifier, password)),
    [startSession],
  )

  const register = useCallback(
    async (request: RegisterRequest) => startSession(await authApi.register(request)),
    [startSession],
  )

  const logout = useCallback(() => {
    tokenStorage.clear()
    setUser(null)
  }, [])

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      initialising,
      isAuthenticated: user !== null,
      isAdmin: user?.role === 'ADMIN',
      login,
      register,
      logout,
      setUser,
    }),
    [user, initialising, login, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used inside <AuthProvider>')
  }
  return context
}
