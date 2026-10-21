import styles from './BookingStepper.module.css'

const STEPS = ['Flights', 'Passengers', 'Seats', 'Payment', 'Confirmation']

interface BookingStepperProps {
  current: string
}

/** Slim progress indicator for the booking flow. */
export default function BookingStepper({ current }: BookingStepperProps) {
  const currentIndex = STEPS.indexOf(current)
  return (
    <div className={`${styles.wrapper} no-print`}>
      <div className="container">
        <p className={styles.mobileLabel}>
          Step {currentIndex + 1} of {STEPS.length}: <strong>{current}</strong>
        </p>
        <ol className={styles.steps} aria-label="Booking progress">
          {STEPS.map((step, index) => {
            const state = index < currentIndex ? 'done' : index === currentIndex ? 'current' : 'upcoming'
            return (
              <li key={step} className={`${styles.step} ${styles[state]}`} aria-current={state === 'current' ? 'step' : undefined}>
                <span className={styles.bar} />
                <span className={styles.label}>{step}</span>
              </li>
            )
          })}
        </ol>
      </div>
    </div>
  )
}
