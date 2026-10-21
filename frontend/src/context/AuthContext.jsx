import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { authApi } from '../api/authApi'
import { userApi } from '../api/userApi'
import { tokenStorage } from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [initialising, setInitialising] = useState(Boolean(tokenStorage.get()))

  const refreshUser = useCallback(async () => {
    const profile = await userApi.me()
    setUser(profile)
    return profile
  }, [])

  useEffect(() => {
    if (!tokenStorage.get()) return
    refreshUser()
      .catch(() => tokenStorage.clear())
      .finally(() => setInitialising(false))
  }, [refreshUser])

  useEffect(() => {
    const onExpired = () => setUser(null)
    window.addEventListener('altair:session-expired', onExpired)
    return () => window.removeEventListener('altair:session-expired', onExpired)
  }, [])

  const startSession = useCallback((auth) => {
    tokenStorage.set(auth.accessToken)
    setUser(auth.user)
    return auth.user
  }, [])

  const login = useCallback(
    async (identifier, password) => startSession(await authApi.login(identifier, password)),
    [startSession],
  )

  const register = useCallback(async (payload) => startSession(await authApi.register(payload)), [startSession])

  const logout = useCallback(() => {
    tokenStorage.clear()
    setUser(null)
  }, [])

  const value = useMemo(
    () => ({
      user,
      initialising,
      isAuthenticated: Boolean(user),
      isAdmin: user?.role === 'ADMIN',
      login,
      register,
      logout,
      refreshUser,
      setUser,
    }),
    [user, initialising, login, register, logout, refreshUser],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used within AuthProvider')
  return context
}
