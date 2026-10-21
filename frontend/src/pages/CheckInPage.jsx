import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { Clock, Luggage, Smartphone } from 'lucide-react'
import { checkInApi } from '../api/checkInApi'
import PageHeader from '../components/layout/PageHeader'
import RetrieveBookingForm from '../components/booking/RetrieveBookingForm'
import CheckInSegmentCard from '../components/checkin/CheckInSegmentCard'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import PageLoader from '../components/ui/PageLoader'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { parseApiError } from '../utils/errors'
import { manageSession } from '../utils/manageSession'
import pageStyles from './RetrieveBookingPage.module.css'
import styles from './CheckInPage.module.css'

const GUIDANCE = [
  { icon: Clock, text: 'Online check-in opens 48 hours and closes 60 minutes before departure' },
  { icon: Smartphone, text: 'Show your mobile boarding pass at security and the gate' },
  { icon: Luggage, text: 'Bag drop counters close 60 minutes before departure' },
]

export default function CheckInPage() {
  useDocumentTitle('Online check-in')
  const location = useLocation()
  const navigate = useNavigate()
  const [credentials, setCredentials] = useState(null)
  const [overview, setOverview] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [submittingSegment, setSubmittingSegment] = useState(null)

  const retrieve = async (pnr, lastName) => {
    const data = await checkInApi.retrieve(pnr, lastName)
    manageSession.remember(pnr, lastName)
    setCredentials({ pnr, lastName })
    setOverview(data)
  }

  useEffect(() => {
    const prefill = location.state
    if (prefill?.pnr && prefill?.lastName) {
      setLoading(true)
      retrieve(prefill.pnr, prefill.lastName)
        .catch((e) => setError(parseApiError(e).message))
        .finally(() => setLoading(false))
    }
  }, [location.state])

  const checkIn = async (segmentId, passengerIds) => {
    setSubmittingSegment(segmentId)
    setError(null)
    try {
      await checkInApi.checkIn(credentials.pnr, segmentId, {
        lastName: credentials.lastName,
        passengerIds,
        acceptDangerousGoodsDeclaration: true,
        confirmTravelDocuments: true,
      })
      navigate(`/check-in/${credentials.pnr}/boarding-passes`)
    } catch (e) {
      setError(parseApiError(e).message)
    } finally {
      setSubmittingSegment(null)
    }
  }

  return (
    <>
      <PageHeader
        eyebrow="Online check-in"
        title={overview ? `Check in for booking ${overview.pnr}` : 'Check in online'}
        description="Save time at the airport. Choose your seat and get your boarding pass."
      />

      {loading && <PageLoader />}

      {!loading && !overview && (
        <div className={`container ${pageStyles.layout}`}>
          <div className={pageStyles.card}>
            {error && <Alert tone="danger">{error}</Alert>}
            <RetrieveBookingForm submitLabel="Start check-in" onRetrieve={retrieve} />
          </div>
          <ul className={pageStyles.features}>
            {GUIDANCE.map(({ icon: Icon, text }) => (
              <li key={text}>
                <Icon size={20} aria-hidden />
                {text}
              </li>
            ))}
          </ul>
        </div>
      )}

      {overview && (
        <div className={`container ${styles.overview}`}>
          {error && <Alert tone="danger">{error}</Alert>}
          {overview.segments.map((segment) => (
            <CheckInSegmentCard
              key={segment.segmentId}
              segment={segment}
              submitting={submittingSegment === segment.segmentId}
              onCheckIn={checkIn}
              onViewPasses={() => navigate(`/check-in/${overview.pnr}/boarding-passes`)}
            />
          ))}
          <div className={styles.footer}>
            <Button variant="secondary" onClick={() => navigate(`/trips/${overview.pnr}`)}>
              Manage this booking
            </Button>
          </div>
        </div>
      )}
    </>
  )
}
