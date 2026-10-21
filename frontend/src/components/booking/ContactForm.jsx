import { DIAL_CODES } from '../../utils/constants'
import Card from '../ui/Card'
import SelectField from '../ui/SelectField'
import TextField from '../ui/TextField'
import styles from './ContactForm.module.css'

export default function ContactForm({ contact, errors = {}, onChange }) {
  return (
    <Card title="Contact details" subtitle="We'll send your e-ticket and any flight disruption updates here.">
      <div className={styles.grid}>
        <TextField
          label="Email address"
          type="email"
          autoComplete="email"
          value={contact.email}
          onChange={(e) => onChange({ email: e.target.value })}
          error={errors.email}
        />
        <div className={styles.phone}>
          <SelectField
            label="Code"
            value={contact.phoneCountryCode}
            onChange={(e) => onChange({ phoneCountryCode: e.target.value })}
            options={DIAL_CODES}
            error={errors.phoneCountryCode}
          />
          <TextField
            label="Mobile number"
            inputMode="numeric"
            autoComplete="tel-national"
            value={contact.phoneNumber}
            onChange={(e) => onChange({ phoneNumber: e.target.value.replace(/\D/g, '') })}
            error={errors.phoneNumber}
          />
        </div>
      </div>
    </Card>
  )
}
