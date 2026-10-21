import { useParams } from 'react-router-dom'
import { Printer, Ticket } from 'lucide-react'
import { checkInApi } from '../api/checkInApi'
import PageHeader from '../components/layout/PageHeader'
import BoardingPass from '../components/checkin/BoardingPass'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import EmptyState from '../components/ui/EmptyState'
import PageLoader from '../components/ui/PageLoader'
import { useAsync } from '../hooks/useAsync'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { manageSession } from '../utils/manageSession'
import styles from './BoardingPassesPage.module.css'

export default function BoardingPassesPage() {
  useDocumentTitle('Boarding passes')
  const { pnr = '' } = useParams()
  const lastName = manageSession.lastNameFor(pnr)
  // Without a remembered last name we can't look the booking up, so load nothing.
  const { data: passes, error, loading } = useAsync(
    () => (lastName ? checkInApi.boardingPasses(pnr, lastName) : Promise.resolve([])),
    [pnr, lastName],
  )

  if (!lastName) {
    return (
      <div className="container">
        <EmptyState
          icon={Ticket}
          title="Retrieve your booking first"
          description="Enter your booking reference and last name to view boarding passes."
          action={<Button to="/check-in">Go to check-in</Button>}
        />
      </div>
    )
  }

  return (
    <>
      <PageHeader eyebrow="You're checked in" title="Boarding passes" description={`Booking reference ${pnr}`}>
        <Button variant="accent" icon={Printer} onClick={() => window.print()}>
          Print boarding passes
        </Button>
      </PageHeader>
      <div className={`container ${styles.page}`}>
        {loading && <PageLoader />}
        {error && <Alert tone="danger">{error.message}</Alert>}
        {passes && passes.length === 0 && (
          <EmptyState icon={Ticket} title="No boarding passes yet" description="Check in to generate your boarding passes." action={<Button to="/check-in">Check in</Button>} />
        )}
        {passes && passes.length > 0 && (
          <>
            <Alert tone="info" className="no-print">
              Be at the boarding gate before the boarding time shown. The gate closes 15 minutes before departure. Gate numbers can
              change, so check the airport screens.
            </Alert>
            {passes.map((pass) => (
              <BoardingPass key={`${pass.flight.flightId}-${pass.sequenceNumber}`} pass={pass} />
            ))}
          </>
        )}
      </div>
    </>
  )
}
