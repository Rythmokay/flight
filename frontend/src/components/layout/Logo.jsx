import { Link } from 'react-router-dom'
import styles from './Logo.module.css'

export default function Logo() {
  return (
    <Link to="/" className={styles.logo} aria-label="Altair Airways home">
      <svg viewBox="0 0 32 32" width="28" height="28" aria-hidden>
        <rect width="32" height="32" rx="8" fill="#2563eb" />
        <path d="M16 7 L24 24 L16 20 L8 24 Z" fill="#ffffff" />
      </svg>
      <span className={styles.wordmark}>Altair</span>
    </Link>
  )
}
