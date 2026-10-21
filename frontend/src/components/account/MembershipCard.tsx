import type { UserProfile } from '../../types/user'
import { formatDateTime, formatEnum } from '../../utils/format'
import styles from './MembershipCard.module.css'

const TIERS = [
  { tier: 'BLUE', miles: 0 },
  { tier: 'SILVER', miles: 25000 },
  { tier: 'GOLD', miles: 50000 },
  { tier: 'PLATINUM', miles: 100000 },
]

interface MembershipCardProps {
  user: UserProfile
}

export default function MembershipCard({ user }: MembershipCardProps) {
  const currentIndex = TIERS.findIndex((level) => level.tier === user.loyaltyTier)
  const next = TIERS[currentIndex + 1]
  const progress = next
    ? Math.min(100, Math.round(((user.milesBalance - TIERS[currentIndex].miles) / (next.miles - TIERS[currentIndex].miles)) * 100))
    : 100

  return (
    <section className={styles.card}>
      <div className={styles.top}>
        <span className={styles.programme}>Rythm Miles</span>
        <span className={styles.tier}>{formatEnum(user.loyaltyTier)}</span>
      </div>
      <div className={styles.name}>
        {user.firstName} {user.lastName}
      </div>
      <div className={styles.number}>{user.loyaltyNumber.replace(/^(AX)(\d{3})(\d{3})(\d{3})$/, '$1 $2 $3 $4')}</div>

      <div className={styles.miles}>
        <strong className="tabular">{user.milesBalance.toLocaleString('en-IN')}</strong> miles
      </div>
      {next ? (
        <div className={styles.progress}>
          <div className={styles.bar}>
            <span style={{ width: `${progress}%` }} />
          </div>
          <span>
            {(next.miles - user.milesBalance).toLocaleString('en-IN')} miles to {formatEnum(next.tier)}
          </span>
        </div>
      ) : (
        <p className={styles.progressText}>You have reached our highest tier.</p>
      )}
      <p className={styles.since}>Member since {formatDateTime(user.memberSince).split(',')[0]}</p>
    </section>
  )
}
