import type { ReactNode } from 'react'
import { CircleAlert, CircleCheck, Info, TriangleAlert, type LucideIcon } from 'lucide-react'
import styles from './Alert.module.css'

type AlertTone = 'info' | 'success' | 'warning' | 'danger'

const ICONS: Record<AlertTone, LucideIcon> = {
  info: Info,
  success: CircleCheck,
  warning: TriangleAlert,
  danger: CircleAlert,
}

interface AlertProps {
  tone?: AlertTone
  title?: string
  children?: ReactNode
  /** Optional button shown on the right. */
  action?: ReactNode
  className?: string
}

export default function Alert({ tone = 'info', title, children, action, className = '' }: AlertProps) {
  const Icon = ICONS[tone]
  return (
    <div className={`${styles.alert} ${styles[tone]} ${className}`} role={tone === 'danger' ? 'alert' : 'status'}>
      <Icon size={20} className={styles.icon} aria-hidden />
      <div className={styles.body}>
        {title && <p className={styles.title}>{title}</p>}
        {children && <div className={styles.text}>{children}</div>}
      </div>
      {action && <div className={styles.action}>{action}</div>}
    </div>
  )
}
