import { Link } from 'react-router-dom'
import { AIRLINE } from '../../utils/constants'
import styles from './SiteFooter.module.css'

const CURRENT_YEAR = new Date().getFullYear()

const LINKS = [
  { to: '/manage-booking', label: 'Manage booking' },
  { to: '/check-in', label: 'Check-in' },
  { to: '/flight-status', label: 'Flight status' },
  { to: '/register', label: 'Altair Miles' },
]

export default function SiteFooter() {
  return (
    <footer className={`${styles.footer} no-print`}>
      <div className={`container ${styles.inner}`}>
        <span>
          © {CURRENT_YEAR} {AIRLINE.name}
        </span>
        <nav className={styles.links} aria-label="Footer">
          {LINKS.map((link) => (
            <Link key={link.to} to={link.to}>
              {link.label}
            </Link>
          ))}
        </nav>
        <span className="tabular">Support {AIRLINE.supportPhone}</span>
      </div>
    </footer>
  )
}
