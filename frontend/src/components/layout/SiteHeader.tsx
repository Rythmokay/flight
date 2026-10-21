import { useEffect, useRef, useState } from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { ChevronDown, LayoutDashboard, LogOut, Menu, Plane, UserRound, X } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { formatEnum } from '../../utils/format'
import Logo from './Logo'
import styles from './SiteHeader.module.css'

const NAV_ITEMS = [
  { to: '/', label: 'Book', end: true },
  { to: '/manage-booking', label: 'Manage booking' },
  { to: '/check-in', label: 'Check-in' },
  { to: '/flight-status', label: 'Flight status' },
]

export default function SiteHeader() {
  const { user, isAdmin, logout } = useAuth()
  const navigate = useNavigate()
  const [menuOpen, setMenuOpen] = useState(false)
  const [mobileOpen, setMobileOpen] = useState(false)
  const menuRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const onClick = (e: MouseEvent) => menuRef.current && !menuRef.current.contains(e.target as Node) && setMenuOpen(false)
    document.addEventListener('mousedown', onClick)
    return () => document.removeEventListener('mousedown', onClick)
  }, [])

  const handleLogout = () => {
    logout()
    setMenuOpen(false)
    navigate('/')
  }

  return (
    <header className={`${styles.header} no-print`}>
      <div className={`container ${styles.inner}`}>
        <Logo />

        <nav className={`${styles.nav} ${mobileOpen ? styles.navOpen : ''}`} aria-label="Primary">
          {NAV_ITEMS.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              onClick={() => setMobileOpen(false)}
              className={({ isActive }) => `${styles.navLink} ${isActive ? styles.active : ''}`}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className={styles.account}>
          {user ? (
            <div className={styles.menuWrapper} ref={menuRef}>
              <button
                type="button"
                className={styles.memberButton}
                onClick={() => setMenuOpen((open) => !open)}
                aria-expanded={menuOpen}
              >
                <span className={styles.avatar}>{user.firstName.charAt(0)}</span>
                <span className={styles.memberText}>
                  <span className={styles.memberName}>{user.firstName}</span>
                  <span className={styles.memberTier}>
                    {isAdmin
                      ? 'Staff account'
                      : `${formatEnum(user.loyaltyTier)} · ${user.milesBalance.toLocaleString('en-IN')} miles`}
                  </span>
                </span>
                <ChevronDown size={16} aria-hidden />
              </button>
              {menuOpen && (
                <div className={styles.menu} role="menu">
                  <div className={styles.menuHeader}>
                    <strong>
                      {user.firstName} {user.lastName}
                    </strong>
                    <span>{isAdmin ? user.email : `Rythm Miles ${user.loyaltyNumber}`}</span>
                  </div>
                  <NavLink to="/account/trips" className={styles.menuItem} onClick={() => setMenuOpen(false)}>
                    <Plane size={16} /> My trips
                  </NavLink>
                  <NavLink to="/account/profile" className={styles.menuItem} onClick={() => setMenuOpen(false)}>
                    <UserRound size={16} /> Profile and preferences
                  </NavLink>
                  {isAdmin && (
                    <NavLink to="/admin" className={styles.menuItem} onClick={() => setMenuOpen(false)}>
                      <LayoutDashboard size={16} /> Operations console
                    </NavLink>
                  )}
                  <button type="button" className={styles.menuItem} onClick={handleLogout}>
                    <LogOut size={16} /> Sign out
                  </button>
                </div>
              )}
            </div>
          ) : (
            <div className={styles.authLinks}>
              <NavLink to="/login" className={styles.signIn}>
                Sign in
              </NavLink>
              <NavLink to="/register" className={styles.join}>
                Sign up
              </NavLink>
            </div>
          )}
          <button
            type="button"
            className={styles.mobileToggle}
            onClick={() => setMobileOpen((open) => !open)}
            aria-label={mobileOpen ? 'Close menu' : 'Open menu'}
          >
            {mobileOpen ? <X size={22} /> : <Menu size={22} />}
          </button>
        </div>
      </div>
    </header>
  )
}
