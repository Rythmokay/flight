import { useState } from 'react'
import { parseApiError } from '../../utils/errors'
import Alert from '../ui/Alert'
import Button from '../ui/Button'
import TextField from '../ui/TextField'
import styles from './RetrieveBookingForm.module.css'

/** Booking reference + last name form shared by Manage booking and Check-in. */
export default function RetrieveBookingForm({ submitLabel, onRetrieve }) {
  const [pnr, setPnr] = useState('')
  const [lastName, setLastName] = useState('')
  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  const onSubmit = async (e) => {
    e.preventDefault()
    const next = {}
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
        onChange={(e) => setPnr(e.target.value.toUpperCase())}
        error={errors.pnr}
        placeholder="e.g. K7Q2MX"
        hint="6 characters, shown on your confirmation and e-ticket"
        autoComplete="off"
      />
      <TextField
        label="Last name"
        value={lastName}
        onChange={(e) => setLastName(e.target.value)}
        error={errors.lastName}
        hint="Of any passenger on the booking"
      />
      <Button type="submit" size="lg" fullWidth loading={submitting}>
        {submitLabel}
      </Button>
    </form>
  )
}
