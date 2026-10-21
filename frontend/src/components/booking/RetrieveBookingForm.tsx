import { useState, type FormEvent } from 'react'
import type { FormErrors } from '../../utils/passengerValidation'
import { parseApiError } from '../../utils/errors'
import Alert from '../ui/Alert'
import Button from '../ui/Button'
import TextField from '../ui/TextField'
import styles from './RetrieveBookingForm.module.css'

/** Booking reference + last name form shared by Manage booking and Check-in. */
interface RetrieveBookingFormProps {
  submitLabel: string
  /** Looks up the booking; throw (e.g. let the API error through) to show a message. */
  onRetrieve: (pnr: string, lastName: string) => Promise<void>
}

export default function RetrieveBookingForm({ submitLabel, onRetrieve }: RetrieveBookingFormProps) {
  const [pnr, setPnr] = useState('')
  const [lastName, setLastName] = useState('')
  const [errors, setErrors] = useState<FormErrors>({})
  const [formError, setFormError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  const onSubmit = async (event: FormEvent) => {
    event.preventDefault()
    const next: FormErrors = {}
    if (!/^[A-Za-z0-9]{6}$/.test(pnr.trim())) next.pnr = 'Your booking reference has 6 letters and numbers'
    if (!lastName.trim()) next.lastName = "Enter a passenger's last name"
    setErrors(next)
    if (Object.keys(next).length) return

    setSubmitting(true)
    setFormError(null)
    try {
      await onRetrieve(pnr.trim().toUpperCase(), lastName.trim())
    } catch (err) {
      setFormError(parseApiError(err).message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form onSubmit={onSubmit} noValidate className={styles.form}>
      {formError && <Alert tone="danger">{formError}</Alert>}
      <TextField
        label="Booking reference (PNR)"
        value={pnr}
        maxLength={6}
        onChange={(event) => setPnr(event.target.value.toUpperCase())}
        error={errors.pnr}
        placeholder="e.g. K7Q2MX"
        hint="6 characters, shown on your confirmation and e-ticket"
        autoComplete="off"
      />
      <TextField
        label="Last name"
        value={lastName}
        onChange={(event) => setLastName(event.target.value)}
        error={errors.lastName}
        hint="Of any passenger on the booking"
      />
      <Button type="submit" size="lg" fullWidth loading={submitting}>
        {submitLabel}
      </Button>
    </form>
  )
}
