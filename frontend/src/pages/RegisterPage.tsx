import { useState, type ChangeEvent, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import AuthLayout from '../components/account/AuthLayout'
import PasswordField from '../components/account/PasswordField'
import PasswordRules from '../components/account/PasswordRules'
import { isStrongPassword } from '../utils/passwordRules'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import Checkbox from '../components/ui/Checkbox'
import SelectField from '../components/ui/SelectField'
import TextField from '../components/ui/TextField'
import { useAuth } from '../context/AuthContext'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { COUNTRIES, DIAL_CODES, GENDERS, TITLES_BY_TYPE } from '../utils/constants'
import type { Gender, Title } from '../types/common'
import { parseApiError } from '../utils/errors'
import type { FormErrors } from '../utils/passengerValidation'
import styles from './AuthPages.module.css'

const NAME_PATTERN = /^[A-Za-z][A-Za-z '-]{0,59}$/

/** Everything typed into the sign-up form. Selects start empty (''). */
interface RegisterForm {
  title: Title | ''
  firstName: string
  lastName: string
  dateOfBirth: string
  gender: Gender | ''
  nationality: string
  email: string
  phoneCountryCode: string
  phoneNumber: string
  password: string
  confirmPassword: string
  acceptTerms: boolean
}

const initialForm: RegisterForm = {
  title: '',
  firstName: '',
  lastName: '',
  dateOfBirth: '',
  gender: '',
  nationality: 'IN',
  email: '',
  phoneCountryCode: '+91',
  phoneNumber: '',
  password: '',
  confirmPassword: '',
  acceptTerms: false,
}

function validate(form: RegisterForm): FormErrors {
  const errors: FormErrors = {}
  if (!form.title) errors.title = 'Select a title'
  if (!NAME_PATTERN.test(form.firstName.trim())) errors.firstName = 'Enter your first name as on your passport'
  if (!NAME_PATTERN.test(form.lastName.trim())) errors.lastName = 'Enter your last name as on your passport'
  if (!form.dateOfBirth) errors.dateOfBirth = 'Enter your date of birth'
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) errors.email = 'Enter a valid email address'
  if (!/^\d{6,15}$/.test(form.phoneNumber)) errors.phoneNumber = 'Enter a valid mobile number'
  if (!isStrongPassword(form.password)) errors.password = 'Your password does not meet the requirements'
  if (form.password !== form.confirmPassword) errors.confirmPassword = 'Passwords do not match'
  if (!form.acceptTerms) errors.acceptTerms = 'Please accept to continue'
  return errors
}

export default function RegisterPage() {
  useDocumentTitle('Join Rythm Miles')
  const { register, isAuthenticated } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [form, setForm] = useState<RegisterForm>(initialForm)
  const [errors, setErrors] = useState<FormErrors>({})
  const [formError, setFormError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  if (isAuthenticated && !submitting) return <Navigate to="/account/profile" replace />

  /** Returns a change handler that stores the input's value (or tick state) in `field`. */
  const set = (field: keyof RegisterForm) => (event: ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const target = event.target
    const value = target instanceof HTMLInputElement && target.type === 'checkbox' ? target.checked : target.value
    setForm((current) => ({ ...current, [field]: value }))
  }

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault()
    const next = validate(form)
    setErrors(next)
    if (Object.keys(next).length) return

    setSubmitting(true)
    setFormError(null)
    try {
      await register({
        title: form.title as Title, // validate() has made sure a title was chosen
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        email: form.email.trim(),
        phoneCountryCode: form.phoneCountryCode,
        phoneNumber: form.phoneNumber,
        dateOfBirth: form.dateOfBirth,
        gender: form.gender || undefined,
        nationality: form.nationality,
        password: form.password,
        acceptTerms: form.acceptTerms,
      })
      navigate(location.state?.from || '/account/profile', { replace: true, state: { welcome: true } })
    } catch (err) {
      const parsed = parseApiError(err)
      setFormError(parsed.message)
      setErrors(parsed.fieldErrors)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <AuthLayout wide title="Create your account" subtitle="Join Rythm Miles for free and get 1,000 welcome miles.">
      <form onSubmit={onSubmit} noValidate className={styles.card}>
        {formError && <Alert tone="danger">{formError}</Alert>}

        <div className={styles.section}>
          <h2 className={styles.sectionTitle}>Personal details</h2>
          <p className={styles.sectionHint}>Your name must match your passport or government-issued photo ID exactly.</p>
          <div className={styles.grid3}>
            <SelectField label="Title" value={form.title} onChange={set('title')} options={TITLES_BY_TYPE.ADT} placeholder="Select" error={errors.title} />
            <TextField label="First name" autoComplete="given-name" value={form.firstName} onChange={set('firstName')} error={errors.firstName} />
            <TextField label="Last name (surname)" autoComplete="family-name" value={form.lastName} onChange={set('lastName')} error={errors.lastName} />
          </div>
          <div className={styles.grid2}>
            <TextField label="Date of birth" type="date" autoComplete="bday" value={form.dateOfBirth} onChange={set('dateOfBirth')} error={errors.dateOfBirth} hint="You must be 16 or older to join" />
            <SelectField label="Gender" value={form.gender} onChange={set('gender')} options={GENDERS} placeholder="Select" optional />
          </div>
          <SelectField label="Nationality" value={form.nationality} onChange={set('nationality')} options={COUNTRIES} error={errors.nationality} />
        </div>

        <div className={styles.section}>
          <h2 className={styles.sectionTitle}>Contact details</h2>
          <div className={styles.grid2}>
            <TextField label="Email address" type="email" autoComplete="email" value={form.email} onChange={set('email')} error={errors.email} hint="You'll use this to sign in" />
            <div className={styles.phone}>
              <SelectField label="Country code" value={form.phoneCountryCode} onChange={set('phoneCountryCode')} options={DIAL_CODES} />
              <TextField
                label="Mobile number"
                inputMode="numeric"
                autoComplete="tel-national"
                value={form.phoneNumber}
                onChange={(event) => setForm((current) => ({ ...current, phoneNumber: event.target.value.replace(/\D/g, '') }))}
                error={errors.phoneNumber}
              />
            </div>
          </div>
        </div>

        <div className={styles.section}>
          <h2 className={styles.sectionTitle}>Create a password</h2>
          <div className={styles.grid2}>
            <div>
              <PasswordField label="Password" autoComplete="new-password" value={form.password} onChange={set('password')} error={errors.password} />
              <PasswordRules password={form.password} />
            </div>
            <PasswordField label="Confirm password" autoComplete="new-password" value={form.confirmPassword} onChange={set('confirmPassword')} error={errors.confirmPassword} />
          </div>
          <Checkbox
            checked={form.acceptTerms}
            onChange={set('acceptTerms')}
            error={errors.acceptTerms}
            label="I agree to the Rythm Miles programme terms, the Conditions of Carriage and the Privacy Policy."
          />
        </div>

        <Button type="submit" size="lg" fullWidth loading={submitting}>
          Create account
        </Button>
        <p className={styles.switch}>
          Already a member?{' '}
          <Link to="/login" state={location.state}>
            Sign in
          </Link>
        </p>
      </form>
    </AuthLayout>
  )
}
