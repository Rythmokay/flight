import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import AuthLayout from '../components/account/AuthLayout'
import PasswordField from '../components/account/PasswordField'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import TextField from '../components/ui/TextField'
import { useAuth } from '../context/AuthContext'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { parseApiError } from '../utils/errors'
import type { FormErrors } from '../utils/passengerValidation'
import styles from './AuthPages.module.css'

export default function LoginPage() {
  useDocumentTitle('Sign in')
  const { login, isAuthenticated } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const redirectTo = location.state?.from || '/'

  const [identifier, setIdentifier] = useState('')
  const [password, setPassword] = useState('')
  const [errors, setErrors] = useState<FormErrors>({})
  const [formError, setFormError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  if (isAuthenticated && !submitting) return <Navigate to={redirectTo} replace />

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault()
    const next: FormErrors = {}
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
      subtitle={location.state?.from ? 'Please sign in to continue with your booking.' : 'Welcome back to Rythm Miles.'}
    >
      <form onSubmit={onSubmit} noValidate className={styles.card}>
        {formError && <Alert tone="danger">{formError}</Alert>}
        <TextField
          label="Email or Rythm Miles number"
          autoComplete="username"
          value={identifier}
          onChange={(event) => setIdentifier(event.target.value)}
          error={errors.identifier}
          placeholder="name@example.com or AX123456789"
        />
        <PasswordField
          label="Password"
          autoComplete="current-password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          error={errors.password}
        />
        <Button type="submit" size="lg" fullWidth loading={submitting}>
          Sign in
        </Button>
        <p className={styles.switch}>
          Not a member yet?{' '}
          <Link to="/register" state={location.state}>
            Join Rythm Miles
          </Link>
        </p>
      </form>
      <Alert tone="info" title="Demo accounts" className={styles.demo}>
        Member: demo@rythmairways.com / Demo@1234
        <br />
        Operations: admin@rythmairways.com / Admin@1234
      </Alert>
    </AuthLayout>
  )
}
