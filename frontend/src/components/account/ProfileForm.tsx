import { useState } from 'react'
import type { FormEvent, ChangeEvent } from 'react'
import type { UserProfile } from '../../types/user'
import type { Title, Gender } from '../../types/common'
import { userApi } from '../../api/userApi'
import { COUNTRIES, DIAL_CODES, GENDERS, TITLES_BY_TYPE } from '../../utils/constants'
import { parseApiError } from '../../utils/errors'
import Alert from '../ui/Alert'
import Button from '../ui/Button'
import Card from '../ui/Card'
import SelectField from '../ui/SelectField'
import TextField from '../ui/TextField'
import styles from './AccountForms.module.css'

interface ProfileFormProps {
  user: UserProfile
  onSaved: (user: UserProfile) => void
}

export default function ProfileForm({ user, onSaved }: ProfileFormProps) {
  const [form, setForm] = useState<{
    title: Title
    firstName: string
    lastName: string
    phoneCountryCode: string
    phoneNumber: string
    dateOfBirth: string
    gender: Gender | ''
    nationality: string
  }>({
    title: user.title,
    firstName: user.firstName,
    lastName: user.lastName,
    phoneCountryCode: user.phoneCountryCode,
    phoneNumber: user.phoneNumber,
    dateOfBirth: user.dateOfBirth || '',
    gender: user.gender || '',
    nationality: user.nationality || '',
  })
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [status, setStatus] = useState<{ tone: 'success' | 'danger' | 'info'; message: string } | null>(null)
  const [saving, setSaving] = useState(false)

  const set = (field: string) => (e: ChangeEvent<HTMLInputElement | HTMLSelectElement>) =>
    setForm((current) => ({ ...current, [field]: e.target.value }))

  const onSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setSaving(true)
    setStatus(null)
    setErrors({})
    try {
      const updated = await userApi.update({
        ...form,
        dateOfBirth: form.dateOfBirth || null,
        gender: (form.gender || null) as Gender | null,
        nationality: form.nationality || null,
      })
      onSaved(updated)
      setStatus({ tone: 'success', message: 'Your profile has been updated.' })
    } catch (err) {
      const parsed = parseApiError(err)
      setErrors(parsed.fieldErrors || {})
      setStatus({ tone: 'danger', message: parsed.message })
    } finally {
      setSaving(false)
    }
  }

  return (
    <Card title="Personal details" subtitle="Used to pre-fill passenger details when you book.">
      <form onSubmit={onSubmit} noValidate className={styles.form}>
        {status && <Alert tone={status.tone}>{status.message}</Alert>}
        <div className={styles.grid3}>
          <SelectField label="Title" value={form.title} onChange={set('title')} options={TITLES_BY_TYPE.ADT} error={errors.title} />
          <TextField label="First name" value={form.firstName} onChange={set('firstName')} error={errors.firstName} />
          <TextField label="Last name" value={form.lastName} onChange={set('lastName')} error={errors.lastName} />
        </div>
        <div className={styles.grid3}>
          <TextField label="Date of birth" type="date" value={form.dateOfBirth} onChange={set('dateOfBirth')} error={errors.dateOfBirth} />
          <SelectField label="Gender" value={form.gender} onChange={set('gender')} options={GENDERS} placeholder="Select" />
          <SelectField label="Nationality" value={form.nationality} onChange={set('nationality')} options={COUNTRIES} placeholder="Select" />
        </div>
        <div className={styles.contactGrid}>
          <TextField label="Email address" value={user.email} disabled hint="Contact us to change your login email" />
          <SelectField label="Country code" value={form.phoneCountryCode} onChange={set('phoneCountryCode')} options={DIAL_CODES} />
          <TextField
            label="Mobile number"
            value={form.phoneNumber}
            inputMode="numeric"
            onChange={(event) => setForm((current) => ({ ...current, phoneNumber: event.target.value.replace(/\D/g, '') }))}
            error={errors.phoneNumber}
          />
        </div>
        <div className={styles.actions}>
          <Button type="submit" loading={saving}>
            Save changes
          </Button>
        </div>
      </form>
    </Card>
  )
}
