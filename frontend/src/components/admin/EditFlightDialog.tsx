import { useState } from 'react'
import { adminApi } from '../../api/adminApi'
import type { AdminFlightRow, SettableFlightStatus } from '../../types/admin'
import { parseApiError } from '../../utils/errors'
import Alert from '../ui/Alert'
import Button from '../ui/Button'
import Modal from '../ui/Modal'
import SelectField from '../ui/SelectField'
import TextField from '../ui/TextField'
import styles from './AdminTables.module.css'

const STATUS_OPTIONS = [
  { value: 'SCHEDULED', label: 'Scheduled (on time)' },
  { value: 'DELAYED', label: 'Delayed' },
  { value: 'CANCELLED', label: 'Cancelled' },
]

interface EditFlightDialogProps {
  row: AdminFlightRow
  onClose: () => void
  onSaved: (updated: AdminFlightRow) => void
}

export default function EditFlightDialog({ row, onClose, onSaved }: EditFlightDialogProps) {
  const [status, setStatus] = useState<SettableFlightStatus>(
    row.operationalStatus === 'CANCELLED' ? 'CANCELLED' : row.delayMinutes > 0 ? 'DELAYED' : 'SCHEDULED',
  )
  const [delayMinutes, setDelayMinutes] = useState(row.delayMinutes || 30)
  const [gate, setGate] = useState(row.flight.departureGate || '')
  const [error, setError] = useState<string | null>(null)
  const [saving, setSaving] = useState(false)

  const save = async () => {
    setSaving(true)
    setError(null)
    try {
      const updated = await adminApi.updateFlight(row.flight.flightId, {
        status,
        delayMinutes: status === 'DELAYED' ? Number(delayMinutes) : 0,
        gate: gate.trim().toUpperCase() || undefined,
      })
      onSaved(updated)
    } catch (e) {
      setError(parseApiError(e).message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <Modal
      open
      onClose={onClose}
      title={`Update ${row.flight.flightNumber} ${row.flight.origin.iataCode}-${row.flight.destination.iataCode}`}
      footer={
        <>
          <Button variant="secondary" onClick={onClose}>
            Close
          </Button>
          <Button onClick={save} loading={saving}>
            Publish update
          </Button>
        </>
      }
    >
      <div className={styles.dialogForm}>
        {error && <Alert tone="danger">{error}</Alert>}
        <SelectField
          label="Operational status"
          value={status}
          onChange={(event) => setStatus(event.target.value as SettableFlightStatus)}
          options={STATUS_OPTIONS}
        />
        {status === 'DELAYED' && (
          <TextField
            label="Delay (minutes)"
            type="number"
            min={15}
            max={1440}
            value={delayMinutes}
            onChange={(event) => setDelayMinutes(Number(event.target.value))}
            hint="Estimated departure is calculated from the scheduled time"
          />
        )}
        <TextField label="Departure gate" value={gate} onChange={(event) => setGate(event.target.value)} />
        {status === 'CANCELLED' && (
          <Alert tone="warning">Cancelling removes the flight from sale. Customers already booked will see the cancellation in Manage booking.</Alert>
        )}
      </div>
    </Modal>
  )
}
