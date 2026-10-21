import { SORT_OPTIONS, TIME_WINDOWS } from '../../utils/flightFilters'
import styles from './ResultsToolbar.module.css'

export default function ResultsToolbar({ count, sort, windows, onSortChange, onWindowsChange }) {
  const toggleWindow = (value) =>
    onWindowsChange(windows.includes(value) ? windows.filter((w) => w !== value) : [...windows, value])

  return (
    <div className={styles.toolbar}>
      <div className={styles.filters}>
        <span className={styles.label}>Departure</span>
        {TIME_WINDOWS.map((w) => (
          <button
            key={w.value}
            type="button"
            aria-pressed={windows.includes(w.value)}
            className={`${styles.chip} ${windows.includes(w.value) ? styles.chipActive : ''}`}
            onClick={() => toggleWindow(w.value)}
          >
            {w.label}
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
        <select id="sort" value={sort} onChange={(e) => onSortChange(e.target.value)} className={styles.select}>
          {SORT_OPTIONS.map((o) => (
            <option key={o.value} value={o.value}>
              {o.label}
            </option>
          ))}
        </select>
      </div>
    </div>
  )
}
