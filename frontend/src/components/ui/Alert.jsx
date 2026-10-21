import { CircleAlert, CircleCheck, Info, TriangleAlert } from 'lucide-react'
import styles from './Alert.module.css'

const ICONS = {
  info: Info,
  success: CircleCheck,
  warning: TriangleAlert,
  danger: CircleAlert,
}

export default function Alert({ tone = 'info', title, children, action, className = '' }) {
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
