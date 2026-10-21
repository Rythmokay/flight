import type { ReactNode } from 'react'
import styles from './SplitLayout.module.css'

interface SplitLayoutProps {
  children: ReactNode
  aside?: ReactNode
}

/** Main column with a sticky summary sidebar, used throughout the booking flow. */
export default function SplitLayout({ children, aside }: SplitLayoutProps) {
  return (
    <div className={`container ${styles.layout}`}>
      <div className={styles.main}>{children}</div>
      {aside && <aside className={styles.aside}>{aside}</aside>}
    </div>
  )
}
