import type { ContactDetails } from '../../types/booking'
import type { FormErrors } from '../../utils/passengerValidation'
import { DIAL_CODES } from '../../utils/constants'
import Card from '../ui/Card'
import SelectField from '../ui/SelectField'
import TextField from '../ui/TextField'
import styles from './ContactForm.module.css'

interface ContactFormProps {
  contact: ContactDetails
  errors?: FormErrors
  onChange: (changes: Partial<ContactDetails>) => void
}

export default function ContactForm({ contact, errors = {}, onChange }: ContactFormProps) {
  return (
    <Card title="Contact details" subtitle="We'll send your e-ticket and any flight disruption updates here.">
      <div className={styles.grid}>
        <TextField
          label="Email address"
          type="email"
          autoComplete="email"
          value={contact.email}
          onChange={(event) => onChange({ email: event.target.value })}
          error={errors.email}
        />
        <div className={styles.phone}>
          <SelectField
            label="Code"
            value={contact.phoneCountryCode}
            onChange={(event) => onChange({ phoneCountryCode: event.target.value })}
            options={DIAL_CODES}
            error={errors.phoneCountryCode}
          />
          <TextField
            label="Mobile number"
            inputMode="numeric"
            autoComplete="tel-national"
            value={contact.phoneNumber}
            onChange={(event) => onChange({ phoneNumber: event.target.value.replace(/\D/g, '') })}
            error={errors.phoneNumber}
          />
        </div>
      </div>
    </Card>
  )
}
