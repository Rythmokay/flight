import type { DashboardStats } from '../../types/admin'
import { formatMoney } from '../../utils/format'
import styles from './StatsGrid.module.css'

interface StatsGridProps {
  stats: DashboardStats
}

export default function StatsGrid({ stats }: StatsGridProps) {
  const items = [
    { label: 'Total bookings', value: stats.totalBookings.toLocaleString('en-IN') },
    { label: 'Ticketed', value: stats.confirmedBookings.toLocaleString('en-IN') },
    { label: 'Awaiting payment', value: stats.heldBookings.toLocaleString('en-IN') },
    { label: 'Cancelled', value: stats.cancelledBookings.toLocaleString('en-IN') },
    { label: 'Bookings, last 24 h', value: stats.bookingsLast24Hours.toLocaleString('en-IN') },
    { label: 'Ticketed revenue', value: formatMoney(stats.confirmedRevenue, stats.currency) },
    { label: 'Departures today', value: stats.flightsToday.toLocaleString('en-IN') },
    { label: 'Members', value: stats.registeredMembers.toLocaleString('en-IN') },
  ]
  return (
    <dl className={styles.grid}>
      {items.map((item) => (
        <div key={item.label} className={styles.stat}>
          <dt>{item.label}</dt>
          <dd className="tabular">{item.value}</dd>
        </div>
      ))}
    </dl>
  )
}
