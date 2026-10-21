import type { ElementType, ReactNode } from 'react'
import styles from './Card.module.css'

interface CardProps {
  /** HTML element to render, e.g. 'section' or 'article'. */
  as?: ElementType
  title?: string
  subtitle?: string
  /** Buttons shown on the right of the header. */
  actions?: ReactNode
  /** Adds padding around the content (default true). */
  padded?: boolean
  className?: string
  children: ReactNode
}

export default function Card({
  as: Component = 'section',
  title,
  subtitle,
  actions,
  padded = true,
  className = '',
  children,
}: CardProps) {
  return (
    <Component className={`${styles.card} ${className}`}>
      {(title || actions) && (
        <header className={styles.header}>
          <div>
            {title && <h2 className={styles.title}>{title}</h2>}
            {subtitle && <p className={styles.subtitle}>{subtitle}</p>}
          </div>
          {actions && <div className={styles.actions}>{actions}</div>}
        </header>
      )}
      <div className={padded ? styles.body : undefined}>{children}</div>
    </Component>
  )
}
