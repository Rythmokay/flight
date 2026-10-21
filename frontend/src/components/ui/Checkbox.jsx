import styles from './Field.module.css'

export default function Checkbox({ label, error, ...inputProps }) {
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
