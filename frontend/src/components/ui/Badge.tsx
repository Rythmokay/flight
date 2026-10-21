import type { ReactNode } from 'react'
import type { Tone } from '../../utils/constants'
import styles from './Badge.module.css'

export default function Badge({ tone = 'neutral', children }: { tone?: Tone; children: ReactNode }) {
  return <span className={`${styles.badge} ${styles[tone]}`}>{children}</span>
}
