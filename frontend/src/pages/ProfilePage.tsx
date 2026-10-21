import { useLocation } from 'react-router-dom'
import PageHeader from '../components/layout/PageHeader'
import ChangePasswordForm from '../components/account/ChangePasswordForm'
import MembershipCard from '../components/account/MembershipCard'
import ProfileForm from '../components/account/ProfileForm'
import Alert from '../components/ui/Alert'
import Button from '../components/ui/Button'
import { useAuth } from '../context/AuthContext'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import styles from './ProfilePage.module.css'

export default function ProfilePage() {
  useDocumentTitle('Your profile')
  const { user, setUser } = useAuth()
  const location = useLocation()

  // This page sits behind <ProtectedRoute>, so a signed-in user is always present.
  if (!user) return null

  return (
    <>
      <PageHeader eyebrow="Your account" title={`Welcome, ${user.firstName}`} description="Manage your Rythm Miles membership and personal details." />
      <div className={`container ${styles.layout}`}>
        <aside className={styles.aside}>
          <MembershipCard user={user} />
          <Button variant="secondary" to="/account/trips" fullWidth>
            View my trips
          </Button>
        </aside>
        <div className={styles.main}>
          {location.state?.welcome && (
            <Alert tone="success" title="Welcome to Rythm Miles">
              Your membership number is {user.loyaltyNumber}. We've added 1,000 welcome miles to your account.
            </Alert>
          )}
          <ProfileForm user={user} onSaved={setUser} />
          <ChangePasswordForm />
        </div>
      </div>
    </>
  )
}
