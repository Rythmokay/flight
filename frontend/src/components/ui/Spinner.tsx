import styles from './Spinner.module.css'

interface SpinnerProps {
  size?: number
  /** White spinner for use on coloured buttons. */
  inverse?: boolean
  label?: string
}

export default function Spinner({ size = 20, inverse = false, label = 'Loading' }: SpinnerProps) {
  return (
    <span
      role="status"
      aria-label={label}
      className={`${styles.spinner} ${inverse ? styles.inverse : ''}`}
      style={{ width: size, height: size }}
    />
  )
}
