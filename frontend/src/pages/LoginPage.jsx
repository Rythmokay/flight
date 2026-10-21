import { useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import AuthLayout from '../components/account/AuthLayout'
import PasswordField from '../components/account/PasswordField'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import TextField from '../components/ui/TextField'
import { useAuth } from '../context/AuthContext'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { parseApiError } from '../utils/errors'
import styles from './AuthPages.module.css'

export default function LoginPage() {
  useDocumentTitle('Sign in')
  const { login, isAuthenticated } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const redirectTo = location.state?.from || '/'

  const [identifier, setIdentifier] = useState('')
  const [password, setPassword] = useState('')
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  if (isAuthenticated && !submitting) return <Navigate to={redirectTo} replace />

  const onSubmit = async (e) => {
    e.preventDefault()
    const next = {}
    if (!identifier.trim()) next.identifier = 'Enter your email or membership number'
    if (!password) next.password = 'Enter your password'
    setErrors(next)
    if (Object.keys(next).length) return

    setSubmitting(true)
    setFormError(null)
    try {
      await login(identifier.trim(), password)
      navigate(redirectTo, { replace: true })
    } catch (err) {
      setFormError(parseApiError(err).message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <AuthLayout
      title="Sign in"
      subtitle={location.state?.from ? 'Please sign in to continue with your booking.' : 'Welcome back to Altair Miles.'}
    >
      <form onSubmit={onSubmit} noValidate className={styles.card}>
        {formError && <Alert tone="danger">{formError}</Alert>}
        <TextField
          label="Email or Altair Miles number"
          autoComplete="username"
          value={identifier}
          onChange={(e) => setIdentifier(e.target.value)}
          error={errors.identifier}
          placeholder="name@example.com or AX123456789"
        />
        <PasswordField
          label="Password"
          autoComplete="current-password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          error={errors.password}
        />
        <Button type="submit" size="lg" fullWidth loading={submitting}>
          Sign in
        </Button>
        <p className={styles.switch}>
          Not a member yet?{' '}
          <Link to="/register" state={location.state}>
            Join Altair Miles
          </Link>
        </p>
      </form>
      <Alert tone="info" title="Demo accounts" className={styles.demo}>
        Member: demo@altairairways.com / Demo@1234
        <br />
        Operations: admin@altairairways.com / Admin@1234
      </Alert>
    </AuthLayout>
  )
}
