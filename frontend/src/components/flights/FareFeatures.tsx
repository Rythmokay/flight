import type { ReactNode } from 'react'
import { Armchair, Award, BadgeCheck, Briefcase, CalendarSync, Coffee, Luggage, RotateCcw, X, type LucideIcon } from 'lucide-react'
import type { FareRules } from '../../types/flight'
import { formatMoney } from '../../utils/format'
import styles from './FareFeatures.module.css'

interface FeatureProps {
  icon: LucideIcon
  included?: boolean
  children: ReactNode
}

function Feature({ icon: Icon, included = true, children }: FeatureProps) {
  return (
    <li className={`${styles.feature} ${included ? '' : styles.excluded}`}>
      {included ? <Icon size={16} aria-hidden /> : <X size={16} aria-hidden />}
      <span>{children}</span>
    </li>
  )
}

interface FareFeaturesProps {
  rules: FareRules
  miles?: number
  currency?: string
}

/** Fare family entitlements, written the way an airline fare rules summary reads. */
export default function FareFeatures({ rules, miles, currency = 'INR' }: FareFeaturesProps) {
  const seatText = rules.preferredSeatIncluded
    ? 'All seats included'
    : rules.standardSeatIncluded
      ? 'Standard seat included'
      : 'Seat selection for a fee'

  return (
    <ul className={styles.list}>
      <Feature icon={Briefcase}>Cabin baggage {rules.cabinBaggageKg} kg</Feature>
      <Feature icon={Luggage}>Checked baggage {rules.checkedBaggageKg} kg</Feature>
      <Feature icon={Armchair} included={rules.standardSeatIncluded}>
        {seatText}
      </Feature>
      <Feature icon={CalendarSync}>
        {rules.changeFee === 0 ? 'Free date change' : `Date change ${formatMoney(rules.changeFee, currency)} + fare difference`}
      </Feature>
      <Feature icon={RotateCcw} included={rules.refundable}>
        {!rules.refundable
          ? 'Non-refundable (taxes refunded)'
          : rules.cancellationFee === 0
            ? 'Fully refundable'
            : `Cancellation fee ${formatMoney(rules.cancellationFee, currency)}`}
      </Feature>
      {rules.priorityServices && <Feature icon={BadgeCheck}>Priority check-in and boarding</Feature>}
      {rules.loungeAccess && <Feature icon={Coffee}>Lounge access</Feature>}
      <Feature icon={Award}>
        {miles !== undefined ? `Earn ${miles.toLocaleString('en-IN')} Rythm Miles` : `${rules.milesEarnPercent}% miles accrual`}
      </Feature>
    </ul>
  )
}
