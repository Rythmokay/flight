import { useCallback, useState } from 'react'
import { adminApi } from '../../api/adminApi'
import { useAsync } from '../../hooks/useAsync'
import type { AdminFlightRow } from '../../types/admin'
import { addDays, formatTime, todayIso } from '../../utils/format'
import Alert from '../ui/Alert'
import Button from '../ui/Button'
import PageLoader from '../ui/PageLoader'
import { FlightStatusBadge } from '../ui/StatusBadge'
import EditFlightDialog from './EditFlightDialog'
import styles from './AdminTables.module.css'

export default function FlightOpsTable() {
  const [date, setDate] = useState(todayIso())
  const [editing, setEditing] = useState<AdminFlightRow | null>(null)
  const loader = useCallback(() => adminApi.flights(date), [date])
  const { data: rows, error, loading, setData } = useAsync(loader, [loader])

  const onSaved = (updated: AdminFlightRow) => {
    setData((rows || []).map((row) => (row.flight.flightId === updated.flight.flightId ? updated : row)))
    setEditing(null)
  }

  return (
    <section className={styles.section}>
      <div className={styles.toolbar}>
        <h2>Departures</h2>
        <div className={styles.toolbarControls}>
          <Button variant="secondary" size="sm" onClick={() => setDate(addDays(date, -1))}>
            Previous day
          </Button>
          <input type="date" className={styles.dateInput} value={date} onChange={(event) => setDate(event.target.value)} aria-label="Operating date" />
          <Button variant="secondary" size="sm" onClick={() => setDate(addDays(date, 1))}>
            Next day
          </Button>
        </div>
      </div>

      {loading && <PageLoader />}
      {error && <Alert tone="danger">{error.message}</Alert>}
      {rows && (
        <div className={styles.tableWrap}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Flight</th>
                <th>Route</th>
                <th>STD</th>
                <th>STA</th>
                <th>Aircraft</th>
                <th>Gate</th>
                <th>Load factor</th>
                <th>Status</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {rows.map((row) => (
                <tr key={row.flight.flightId}>
                  <td className={styles.strong}>{row.flight.flightNumber}</td>
                  <td>
                    {row.flight.origin.iataCode}-{row.flight.destination.iataCode}
                  </td>
                  <td className="tabular">
                    {formatTime(row.flight.departureLocal)}
                    {row.delayMinutes > 0 && <span className={styles.delay}> +{row.delayMinutes}m</span>}
                  </td>
                  <td className="tabular">{formatTime(row.flight.arrivalLocal)}</td>
                  <td>{row.flight.aircraftCode}</td>
                  <td>
                    {row.flight.departureTerminal}/{row.flight.departureGate}
                  </td>
                  <td>
                    <div className={styles.load}>
                      <span className={styles.loadBar}>
                        <span style={{ width: `${row.loadFactorPercent}%` }} />
                      </span>
                      <span className="tabular">
                        {row.seatsSold}/{row.capacity}
                      </span>
                    </div>
                  </td>
                  <td>
                    <FlightStatusBadge status={row.operationalStatus} />
                  </td>
                  <td>
                    <Button variant="ghost" size="sm" onClick={() => setEditing(row)}>
                      Update
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {editing && (
        <EditFlightDialog key={editing.flight.flightId} row={editing} onClose={() => setEditing(null)} onSaved={onSaved} />
      )}
    </section>
  )
}
