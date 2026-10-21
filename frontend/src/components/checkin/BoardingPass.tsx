import type { BoardingPass as BoardingPassData } from '../../types/checkin'
import { QRCodeSVG } from 'qrcode.react'
import { formatDate, formatTicketNumber, formatTime } from '../../utils/format'
import styles from './BoardingPass.module.css'

interface ItemProps {
  label: string
  value: string | number | null | undefined
  /** Bigger text for the details people look for at the gate. */
  large?: boolean
}

function Item({ label, value, large = false }: ItemProps) {
  return (
    <div className={styles.item}>
      <span className={styles.itemLabel}>{label}</span>
      <span className={`${styles.itemValue} ${large ? styles.large : ''} tabular`}>{value || '-'}</span>
    </div>
  )
}

export default function BoardingPass({ pass }: { pass: BoardingPassData }) {
  const { flight } = pass
  return (
    <article className={styles.pass}>
      <header className={styles.header}>
        <div className={styles.brand}>
          <svg viewBox="0 0 32 32" width="26" height="26" aria-hidden>
            <rect width="32" height="32" rx="8" fill="#ffffff" />
            <path d="M16 7 L24 24 L16 20 L8 24 Z" fill="#2563eb" />
          </svg>
          <span>Rythm Airways</span>
        </div>
        <span className={styles.title}>Boarding pass</span>
        <span className={styles.cabin}>{pass.cabin === 'BUSINESS' ? 'Business' : 'Economy'}</span>
      </header>

      <div className={styles.body}>
        <div className={styles.main}>
          <div className={styles.passenger}>
            <span className={styles.itemLabel}>Passenger</span>
            <strong>{pass.passengerName}</strong>
            {pass.infantName && <span className={styles.infant}>+ Infant {pass.infantName}</span>}
          </div>

          <div className={styles.route}>
            <div>
              <span className={styles.code}>{flight.origin.iataCode}</span>
              <span className={styles.city}>{flight.origin.city}</span>
            </div>
            <span className={styles.plane} aria-hidden>
              ✈
            </span>
            <div className={styles.routeEnd}>
              <span className={styles.code}>{flight.destination.iataCode}</span>
              <span className={styles.city}>{flight.destination.city}</span>
            </div>
          </div>

          <div className={styles.grid}>
            <Item label="Flight" value={flight.flightNumber} />
            <Item label="Date" value={formatDate(flight.departureLocal, { day: '2-digit', month: 'short', year: 'numeric' })} />
            <Item label="Departs" value={formatTime(flight.departureLocal)} />
            <Item label="Terminal" value={flight.departureTerminal} />
            <Item label="Gate" value={flight.departureGate} large />
            <Item label="Boarding" value={formatTime(pass.boardingTimeLocal)} large />
            <Item label="Seat" value={pass.seatNumber} large />
            <Item label="Group" value={pass.boardingGroup} large />
          </div>
        </div>

        <aside className={styles.stub}>
          <QRCodeSVG value={pass.barcodeData} size={132} level="M" marginSize={0} />
          <Item label="Sequence" value={String(pass.sequenceNumber).padStart(3, '0')} />
          <Item label="Booking ref" value={pass.pnr} />
        </aside>
      </div>

      <footer className={styles.footer}>
        <span>E-ticket {formatTicketNumber(pass.ticketNumber)}</span>
        <span>{pass.fareName}</span>
        {pass.frequentFlyerNumber && <span>Rythm Miles {pass.frequentFlyerNumber}</span>}
        {pass.specialServices && <span>SSR {pass.specialServices}</span>}
        {pass.priority && <span className={styles.priority}>Priority</span>}
        {pass.loungeAccess && <span className={styles.priority}>Lounge</span>}
        <span className={styles.gateCloses}>Gate closes {formatTime(pass.gateClosesLocal)}</span>
      </footer>
    </article>
  )
}
