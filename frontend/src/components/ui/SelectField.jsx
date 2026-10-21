import { useId } from 'react'
import styles from './Field.module.css'

export default function SelectField({ label, error, hint, optional, options, placeholder, className = '', id, ...selectProps }) {
  const generatedId = useId()
  const fieldId = id || generatedId

  return (
    <div className={`${styles.field} ${className}`}>
      {label && (
        <label htmlFor={fieldId} className={styles.label}>
          {label} {optional && <span className={styles.optional}>(optional)</span>}
        </label>
      )}
      <select
        id={fieldId}
        className={styles.control}
        aria-invalid={Boolean(error)}
        aria-describedby={error ? `${fieldId}-error` : undefined}
        {...selectProps}
      >
        {placeholder && <option value="">{placeholder}</option>}
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
      {error ? (
        <span id={`${fieldId}-error`} className={styles.error}>
          {error}
        </span>
      ) : (
        hint && <span className={styles.hint}>{hint}</span>
      )}
    </div>
  )
}
