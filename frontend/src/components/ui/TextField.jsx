import { forwardRef, useId } from 'react'
import styles from './Field.module.css'

const TextField = forwardRef(function TextField({ label, error, hint, optional, className = '', id, ...inputProps }, ref) {
  const generatedId = useId()
  const fieldId = id || generatedId
  const describedBy = error ? `${fieldId}-error` : hint ? `${fieldId}-hint` : undefined

  return (
    <div className={`${styles.field} ${className}`}>
      {label && (
        <label htmlFor={fieldId} className={styles.label}>
          {label} {optional && <span className={styles.optional}>(optional)</span>}
        </label>
      )}
      <input
        ref={ref}
        id={fieldId}
        className={styles.control}
        aria-invalid={Boolean(error)}
        aria-describedby={describedBy}
        {...inputProps}
      />
      {error ? (
        <span id={`${fieldId}-error`} className={styles.error}>
          {error}
        </span>
      ) : (
        hint && (
          <span id={`${fieldId}-hint`} className={styles.hint}>
            {hint}
          </span>
        )
      )}
    </div>
  )
})

export default TextField
