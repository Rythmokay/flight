import { useEffect, useId, useRef, useState } from 'react'
import { PlaneLanding, PlaneTakeoff } from 'lucide-react'
import { airportApi } from '../../api/airportApi'
import { useDebounce } from '../../hooks/useDebounce'
import styles from './AirportPicker.module.css'

/**
 * Accessible combobox for choosing an airport by city, airport name or IATA code.
 */
export default function AirportPicker({ label, value, onChange, direction = 'from', error, exclude, allowedCodes }) {
  const [query, setQuery] = useState('')
  const [open, setOpen] = useState(false)
  const [results, setResults] = useState([])
  const [highlight, setHighlight] = useState(0)
  const debounced = useDebounce(query, 200)
  const wrapperRef = useRef(null)
  const inputRef = useRef(null)
  const listId = useId()
  const Icon = direction === 'from' ? PlaneTakeoff : PlaneLanding

  useEffect(() => {
    if (!open) return
    let cancelled = false
    airportApi
      .search(debounced)
      .then((airports) => {
        if (!cancelled) {
          setResults(airports.filter((a) => a.iataCode !== exclude && (!allowedCodes || allowedCodes.has(a.iataCode))))
          setHighlight(0)
        }
      })
      .catch(() => !cancelled && setResults([]))
    return () => {
      cancelled = true
    }
  }, [debounced, open, exclude, allowedCodes])

  useEffect(() => {
    const onClick = (e) => wrapperRef.current && !wrapperRef.current.contains(e.target) && setOpen(false)
    document.addEventListener('mousedown', onClick)
    return () => document.removeEventListener('mousedown', onClick)
  }, [])

  const choose = (airport) => {
    onChange(airport)
    setQuery('')
    setOpen(false)
  }

  const onKeyDown = (e) => {
    if (!open && (e.key === 'ArrowDown' || e.key === 'Enter')) {
      setOpen(true)
      return
    }
    if (e.key === 'ArrowDown') {
      e.preventDefault()
      setHighlight((h) => Math.min(h + 1, results.length - 1))
    } else if (e.key === 'ArrowUp') {
      e.preventDefault()
      setHighlight((h) => Math.max(h - 1, 0))
    } else if (e.key === 'Enter' && results[highlight]) {
      e.preventDefault()
      choose(results[highlight])
    } else if (e.key === 'Escape') {
      setOpen(false)
    }
  }

  return (
    <div className={`${styles.picker} ${error ? styles.invalid : ''}`} ref={wrapperRef}>
      <label className={styles.label} htmlFor={`${listId}-input`}>
        {label}
      </label>
      <div className={styles.inputRow} onClick={() => inputRef.current?.focus()}>
        <Icon size={18} className={styles.icon} aria-hidden />
        {!open && value ? (
          <button type="button" className={styles.selected} onClick={() => setOpen(true)}>
            <span className={styles.city}>{value.city}</span>
            <span className={styles.code}>{value.iataCode}</span>
            <span className={styles.airportName}>{value.name}</span>
          </button>
        ) : (
          <input
            ref={inputRef}
            id={`${listId}-input`}
            className={styles.input}
            placeholder="City or airport"
            value={query}
            autoComplete="off"
            autoFocus={open}
            role="combobox"
            aria-expanded={open}
            aria-controls={listId}
            aria-autocomplete="list"
            onFocus={() => setOpen(true)}
            onChange={(e) => {
              setQuery(e.target.value)
              setOpen(true)
            }}
            onKeyDown={onKeyDown}
          />
        )}
      </div>
      {open && (
        <ul className={styles.list} id={listId} role="listbox">
          {results.length === 0 && (
            <li className={styles.noResults}>
              {query ? `No airports match "${query}"` : 'No destinations available from this airport'}
            </li>
          )}
          {results.map((airport, index) => (
            <li
              key={airport.iataCode}
              role="option"
              aria-selected={index === highlight}
              className={`${styles.option} ${index === highlight ? styles.highlighted : ''}`}
              onMouseEnter={() => setHighlight(index)}
              onMouseDown={(e) => {
                e.preventDefault()
                choose(airport)
              }}
            >
              <span className={styles.optionMain}>
                <strong>{airport.city}</strong>, {airport.country}
                <span className={styles.optionName}>{airport.name}</span>
              </span>
              <span className={styles.optionCode}>{airport.iataCode}</span>
            </li>
          ))}
        </ul>
      )}
      {error && <span className={styles.error}>{error}</span>}
    </div>
  )
}
