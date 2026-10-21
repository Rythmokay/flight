import type { InputHTMLAttributes, ReactNode } from 'react'
import styles from './Field.module.css'

interface CheckboxProps extends InputHTMLAttributes<HTMLInputElement> {
  label: ReactNode
  error?: string
}

export default function Checkbox({ label, error, ...inputProps }: CheckboxProps) {
  return (
    <div className={styles.field}>
      <label className={styles.checkbox}>
        <input type="checkbox" aria-invalid={Boolean(error)} {...inputProps} />
        <span>{label}</span>
      </label>
      {error && <span className={styles.error}>{error}</span>}
    </div>
  )
}
