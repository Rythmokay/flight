import type { ButtonHTMLAttributes, ReactNode } from 'react'
import { Link } from 'react-router-dom'
import type { LucideIcon } from 'lucide-react'
import Spinner from './Spinner'
import styles from './Button.module.css'

type Variant = 'primary' | 'secondary' | 'accent' | 'ghost' | 'danger'
type Size = 'sm' | 'md' | 'lg'

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: Variant
  size?: Size
  fullWidth?: boolean
  /** Shows a spinner and disables the button. */
  loading?: boolean
  /** When set, the button is rendered as a link to this route. */
  to?: string
  /** Icon before the text. */
  icon?: LucideIcon
  /** Icon after the text. */
  iconRight?: LucideIcon
  children?: ReactNode
}

export default function Button({
  variant = 'primary',
  size = 'md',
  fullWidth = false,
  loading = false,
  disabled = false,
  to,
  icon: Icon,
  iconRight: IconRight,
  className = '',
  children,
  type = 'button',
  ...rest
}: ButtonProps) {
  const classes = [styles.button, styles[variant], styles[size], fullWidth ? styles.fullWidth : '', className]
    .filter(Boolean)
    .join(' ')

  const whiteSpinner = variant === 'primary' || variant === 'danger'

  const content = (
    <>
      {loading ? <Spinner size={16} inverse={whiteSpinner} /> : Icon && <Icon size={18} aria-hidden />}
      {children && <span>{children}</span>}
      {IconRight && !loading && <IconRight size={18} aria-hidden />}
    </>
  )

  if (to) {
    return (
      <Link to={to} className={classes}>
        {content}
      </Link>
    )
  }

  return (
    <button type={type} className={classes} disabled={disabled || loading} aria-busy={loading} {...rest}>
      {content}
    </button>
  )
}
