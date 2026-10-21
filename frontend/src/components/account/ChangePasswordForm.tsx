import { useState } from 'react'
import { userApi } from '../../api/userApi'
import { parseApiError } from '../../utils/errors'
import Alert from '../ui/Alert'
import Button from '../ui/Button'
import Card from '../ui/Card'
import PasswordField from './PasswordField'
import PasswordRules from './PasswordRules'
import { isStrongPassword } from '../../utils/passwordRules'
import styles from './AccountForms.module.css'

export default function ChangePasswordForm() {
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [status, setStatus] = useState<{ tone: 'success' | 'danger' | 'info'; message: string } | null>(null)
  const [saving, setSaving] = useState(false)

  const onSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    const next: Record<string, string> = {}
    if (!currentPassword) next.currentPassword = 'Enter your current password'
    if (!isStrongPassword(newPassword)) next.newPassword = 'Your new password does not meet the requirements'
    setErrors(next)
    if (Object.keys(next).length) return

    setSaving(true)
    setStatus(null)
    try {
      await userApi.changePassword({ currentPassword, newPassword })
      setCurrentPassword('')
      setNewPassword('')
      setStatus({ tone: 'success', message: 'Your password has been changed.' })
    } catch (err) {
      setStatus({ tone: 'danger', message: parseApiError(err).message })
    } finally {
      setSaving(false)
    }
  }

  return (
    <Card title="Password">
      <form onSubmit={onSubmit} noValidate className={styles.form}>
        {status && <Alert tone={status.tone}>{status.message}</Alert>}
        <div className={styles.grid2}>
          <PasswordField
            label="Current password"
            autoComplete="current-password"
            value={currentPassword}
            onChange={(event) => setCurrentPassword(event.target.value)}
            error={errors.currentPassword}
          />
          <div>
            <PasswordField
              label="New password"
              autoComplete="new-password"
              value={newPassword}
              onChange={(event) => setNewPassword(event.target.value)}
              error={errors.newPassword}
            />
            <PasswordRules password={newPassword} />
          </div>
        </div>
        <div className={styles.actions}>
          <Button type="submit" variant="secondary" loading={saving}>
            Update password
          </Button>
        </div>
      </form>
    </Card>
  )
}
