import { Link } from 'react-router-dom'
import Spinner from './Spinner'
import styles from './Button.module.css'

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
}) {
  const classes = [styles.button, styles[variant], styles[size], fullWidth && styles.fullWidth, className]
    .filter(Boolean)
    .join(' ')

  const content = (
    <>
      {loading ? <Spinner size={16} inverse={variant === 'primary' || variant === 'danger'} /> : Icon && <Icon size={18} aria-hidden />}
      {children && <span>{children}</span>}
      {IconRight && !loading && <IconRight size={18} aria-hidden />}
    </>
  )

  if (to) {
    return (
      <Link to={to} className={classes} {...rest}>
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
