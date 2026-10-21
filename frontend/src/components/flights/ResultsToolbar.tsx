import type { ChangeEvent } from 'react'
import { SORT_OPTIONS, TIME_WINDOWS, type SortOrder, type TimeWindow } from '../../utils/flightFilters'
import styles from './ResultsToolbar.module.css'

interface ResultsToolbarProps {
  count: number
  sort: SortOrder
  windows: TimeWindow[]
  onSortChange: (sort: SortOrder) => void
  onWindowsChange: (windows: TimeWindow[]) => void
}

export default function ResultsToolbar({ count, sort, windows, onSortChange, onWindowsChange }: ResultsToolbarProps) {
  const toggleWindow = (value: TimeWindow) =>
    onWindowsChange(windows.includes(value) ? windows.filter((window) => window !== value) : [...windows, value])

  return (
    <div className={styles.toolbar}>
      <div className={styles.filters}>
        <span className={styles.label}>Departure</span>
        {TIME_WINDOWS.map((window) => (
          <button
            key={window.value}
            type="button"
            aria-pressed={windows.includes(window.value)}
            className={`${styles.chip} ${windows.includes(window.value) ? styles.chipActive : ''}`}
            onClick={() => toggleWindow(window.value)}
          >
            {window.label}
          </button>
        ))}
        {windows.length > 0 && (
          <button type="button" className={styles.clear} onClick={() => onWindowsChange([])}>
            Clear
          </button>
        )}
      </div>
      <div className={styles.sort}>
        <span className={styles.count}>{count} {count === 1 ? 'flight' : 'flights'}</span>
        <label className={styles.label} htmlFor="sort">
          Sort by
        </label>
        <select id="sort" value={sort} onChange={(e: ChangeEvent<HTMLSelectElement>) => onSortChange(e.target.value as SortOrder)} className={styles.select}>
          {SORT_OPTIONS.map((option) => (
            <option key={option.value} value={option.value}>
              {option.label}
            </option>
          ))}
        </select>
      </div>
    </div>
  )
}
