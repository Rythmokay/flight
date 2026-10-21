import { useState } from 'react'
import { adminApi } from '../../api/adminApi'
import BookingsTable from '../../components/admin/BookingsTable'
import FlightOpsTable from '../../components/admin/FlightOpsTable'
import StatsGrid from '../../components/admin/StatsGrid'
import PageHeader from '../../components/layout/PageHeader'
import Alert from '../../components/ui/Alert'
import PageLoader from '../../components/ui/PageLoader'
import { useAsync } from '../../hooks/useAsync'
import { useDocumentTitle } from '../../hooks/useDocumentTitle'
import styles from './AdminPage.module.css'

const TABS = [
  { key: 'flights', label: 'Flight operations' },
  { key: 'bookings', label: 'Reservations' },
]

export default function AdminPage() {
  useDocumentTitle('Operations console')
  const [tab, setTab] = useState('flights')
  const { data: stats, error, loading } = useAsync(() => adminApi.dashboard(), [])

  return (
    <>
      <PageHeader eyebrow="Operations console" title="Network overview" description="Monitor sales and manage the operating schedule." />
      <div className={`container ${styles.page}`}>
        {loading && <PageLoader />}
        {error && <Alert tone="danger">{error.message}</Alert>}
        {stats && <StatsGrid stats={stats} />}

        <div className={styles.tabs} role="tablist">
          {TABS.map(({ key, label }) => (
            <button
              key={key}
              type="button"
              role="tab"
              aria-selected={tab === key}
              className={`${styles.tab} ${tab === key ? styles.tabActive : ''}`}
              onClick={() => setTab(key)}
            >
              {label}
            </button>
          ))}
        </div>

        {tab === 'flights' ? <FlightOpsTable /> : <BookingsTable />}
      </div>
    </>
  )
}
