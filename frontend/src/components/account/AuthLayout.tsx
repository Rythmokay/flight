import type { ReactNode } from 'react'
import styles from './AuthLayout.module.css'

interface AuthLayoutProps {
  title: string
  subtitle?: string
  wide?: boolean
  children: ReactNode
}

export default function AuthLayout({ title, subtitle, wide = false, children }: AuthLayoutProps) {
  return (
    <div className={`container ${styles.layout}`}>
      <section className={`${styles.column} ${wide ? styles.wide : ''}`}>
        <h1 className={styles.title}>{title}</h1>
        {subtitle && <p className={styles.subtitle}>{subtitle}</p>}
        <div className={styles.form}>{children}</div>
      </section>
    </div>
  )
}
