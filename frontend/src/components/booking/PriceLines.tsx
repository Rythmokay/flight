import { formatMoney } from '../../utils/format'
import styles from './PriceLines.module.css'

/** Label/amount rows with an emphasised total. */
export interface PriceLine {
  label: string
  amount: number
  /** Shown smaller and greyed out, e.g. tax lines. */
  muted?: boolean
  /** Show the line even when the amount is 0. */
  always?: boolean
}

interface PriceLinesProps {
  lines: PriceLine[]
  total?: number
  totalLabel?: string
  currency?: string
}

export default function PriceLines({ lines, total, totalLabel = 'Total', currency }: PriceLinesProps) {
  return (
    <dl className={styles.lines}>
      {lines
        .filter((line) => line.always || Number(line.amount) !== 0)
        .map((line) => (
          <div key={line.label} className={`${styles.row} ${line.muted ? styles.muted : ''}`}>
            <dt>{line.label}</dt>
            <dd className="tabular">{formatMoney(line.amount, currency)}</dd>
          </div>
        ))}
      {total !== undefined && (
        <div className={`${styles.row} ${styles.total}`}>
          <dt>{totalLabel}</dt>
          <dd className="tabular">{formatMoney(total, currency)}</dd>
        </div>
      )}
    </dl>
  )
}
