import { Link } from 'react-router-dom'
import { ArrowRight, CalendarCheck, Clock, Ticket } from 'lucide-react'
import FlightSearchForm from '../components/search/FlightSearchForm'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { addDays, todayIso } from '../utils/format'
import { searchToQuery } from '../utils/searchParams'
import styles from './HomePage.module.css'

const SERVICES = [
  {
    to: '/manage-booking',
    icon: Ticket,
    title: 'Manage booking',
    text: 'Seats, e-tickets and cancellations',
  },
  {
    to: '/check-in',
    icon: CalendarCheck,
    title: 'Check-in',
    text: 'From 48 hours before departure',
  },
  {
    to: '/flight-status',
    icon: Clock,
    title: 'Flight status',
    text: 'Live departures and arrivals',
  },
]

const DESTINATIONS = [
  { from: 'DEL', to: 'BOM', city: 'Mumbai', region: 'Maharashtra' },
  { from: 'BOM', to: 'GOI', city: 'Goa', region: 'Konkan coast' },
  { from: 'DEL', to: 'DXB', city: 'Dubai', region: 'United Arab Emirates' },
  { from: 'DEL', to: 'SIN', city: 'Singapore', region: 'Changi' },
  { from: 'DEL', to: 'LHR', city: 'London', region: 'Heathrow, on the 787-9' },
  { from: 'BLR', to: 'COK', city: 'Kochi', region: 'Kerala' },
]

export default function HomePage() {
  useDocumentTitle('Book flights')
  const departure = addDays(todayIso(), 14)

  const destinationLink = (d: (typeof DESTINATIONS)[number]) =>
    `/flights?${searchToQuery({
      tripType: 'ROUND_TRIP',
      origin: d.from,
      destination: d.to,
      departureDate: departure,
      returnDate: addDays(departure, 5),
      adults: 1,
      children: 0,
      infants: 0,
      cabin: 'ECONOMY',
    })}`

  return (
    <>
      <section className={`container ${styles.hero}`}>
        <h1 className={styles.headline}>Where to next?</h1>
        <p className={styles.lead}>Non-stop flights across India, the Gulf, South-East Asia and London.</p>
        <div className={styles.searchWrap}>
          <FlightSearchForm />
        </div>
      </section>

      <section className={`container ${styles.section}`}>
        <div className={styles.services}>
          {SERVICES.map(({ to, icon: Icon, title, text }) => (
            <Link key={to} to={to} className={styles.service}>
              <span className={styles.serviceIcon}>
                <Icon size={22} aria-hidden />
              </span>
              <span>
                <strong>{title}</strong>
                <span className={styles.serviceText}>{text}</span>
              </span>

            </Link>
          ))}
        </div>
      </section>

      <section className={`container ${styles.section}`}>
        <h2 className={styles.sectionTitle}>Popular routes</h2>
        <div className={styles.destinations}>
          {DESTINATIONS.map((destination) => (
            <Link key={destination.to} to={destinationLink(destination)} className={styles.destination}>
              <span>
                <strong>{destination.city}</strong>
                <span className={styles.region}>{destination.region}</span>
              </span>
              <span className={styles.routeCodes}>
                {destination.from} <ArrowRight size={14} aria-hidden /> {destination.to}
              </span>
            </Link>
          ))}
        </div>
      </section>

    </>
  )
}
