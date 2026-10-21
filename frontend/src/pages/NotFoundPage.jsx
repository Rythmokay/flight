import { MapPinOff } from 'lucide-react'
import Button from '../components/ui/Button'
import EmptyState from '../components/ui/EmptyState'
import { useDocumentTitle } from '../hooks/useDocumentTitle'

export default function NotFoundPage() {
  useDocumentTitle('Page not found')
  return (
    <div className="container">
      <EmptyState
        icon={MapPinOff}
        title="We couldn't find that page"
        description="The page may have moved, or the link may be incorrect."
        action={<Button to="/">Back to home</Button>}
      />
    </div>
  )
}
