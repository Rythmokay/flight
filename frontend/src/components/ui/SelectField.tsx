import { useId, type SelectHTMLAttributes } from 'react'
import type { Option } from '../../types/common'
import styles from './Field.module.css'

interface SelectFieldProps extends SelectHTMLAttributes<HTMLSelectElement> {
  label?: string
  options: Option[]
  /** Text of an empty first option, e.g. "Select". */
  placeholder?: string
  error?: string
  hint?: string
  optional?: boolean
}

/** A labelled drop-down list. */
export default function SelectField({
  label,
  options,
  placeholder,
  error,
  hint,
  optional,
  className = '',
  id,
  ...selectProps
}: SelectFieldProps) {
  const generatedId = useId()
  const fieldId = id || generatedId
  const errorId = `${fieldId}-error`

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
        aria-describedby={error ? errorId : undefined}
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
        <span id={errorId} className={styles.error}>
          {error}
        </span>
      ) : (
        hint && <span className={styles.hint}>{hint}</span>
      )}
    </div>
  )
}
