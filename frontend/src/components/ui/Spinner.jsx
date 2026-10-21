import styles from './Spinner.module.css'

export default function Spinner({ size = 20, inverse = false, label = 'Loading' }) {
  return (
    <span
      role="status"
      aria-label={label}
      className={`${styles.spinner} ${inverse ? styles.inverse : ''}`}
      style={{ width: size, height: size }}
    />
  )
}
