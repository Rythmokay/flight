import { useNavigate } from 'react-router-dom'
import { Armchair, Ban, CalendarCheck, FileText } from 'lucide-react'
import { bookingApi } from '../api/bookingApi'
import PageHeader from '../components/layout/PageHeader'
import RetrieveBookingForm from '../components/booking/RetrieveBookingForm'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { manageSession } from '../utils/manageSession'
import styles from './RetrieveBookingPage.module.css'

const FEATURES = [
  { icon: FileText, text: 'View your itinerary and e-ticket numbers' },
  { icon: Armchair, text: 'Choose or change your seats' },
  { icon: CalendarCheck, text: 'Check in online from 48 hours before departure' },
  { icon: Ban, text: 'Cancel and see your refund amount instantly' },
]

export default function ManageBookingPage() {
  useDocumentTitle('Manage booking')
  const navigate = useNavigate()

  const retrieve = async (pnr: string, lastName: string) => {
    await bookingApi.get(pnr, lastName)
    manageSession.remember(pnr, lastName)
    navigate(`/trips/${pnr}`)
  }

  return (
    <>
      <PageHeader eyebrow="Manage booking" title="Find your booking" description="No account needed. Use the booking reference from your confirmation." />
      <div className={`container ${styles.layout}`}>
        <div className={styles.card}>
          <RetrieveBookingForm submitLabel="Find booking" onRetrieve={retrieve} />
        </div>
        <ul className={styles.features}>
          {FEATURES.map(({ icon: Icon, text }) => (
            <li key={text}>
              <Icon size={20} aria-hidden />
              {text}
            </li>
          ))}
        </ul>
      </div>
    </>
  )
}
