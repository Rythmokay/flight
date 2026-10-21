import { useState } from 'react'
import { CreditCard, Landmark, Lock, Smartphone } from 'lucide-react'
import { NET_BANKING_BANKS } from '../../utils/constants'
import { formatMoney } from '../../utils/format'
import Button from '../ui/Button'
import Checkbox from '../ui/Checkbox'
import SelectField from '../ui/SelectField'
import TextField from '../ui/TextField'
import styles from './PaymentForm.module.css'

const METHODS = [
  { value: 'CARD', label: 'Credit / debit card', icon: CreditCard },
  { value: 'UPI', label: 'UPI', icon: Smartphone },
  { value: 'NET_BANKING', label: 'Net banking', icon: Landmark },
]

const MONTHS = Array.from({ length: 12 }, (_, i) => ({ value: String(i + 1), label: String(i + 1).padStart(2, '0') }))
const YEARS = Array.from({ length: 12 }, (_, i) => {
  const y = new Date().getFullYear() + i
  return { value: String(y), label: String(y) }
})

function formatCardNumber(value) {
  return value
    .replace(/\D/g, '')
    .slice(0, 19)
    .replace(/(.{4})/g, '$1 ')
    .trim()
}

export default function PaymentForm({ amount, currency, submitting, serverErrors = {}, onSubmit }) {
  const [method, setMethod] = useState('CARD')
  const [card, setCard] = useState({ holderName: '', number: '', expiryMonth: '', expiryYear: '', cvv: '' })
  const [upiId, setUpiId] = useState('')
  const [bankCode, setBankCode] = useState('')
  const [acceptFareRules, setAcceptFareRules] = useState(false)
  const [errors, setErrors] = useState({})

  const validate = () => {
    const next = {}
    if (method === 'CARD') {
      if (!card.holderName.trim()) next.holderName = 'Enter the name on the card'
      if (card.number.replace(/\s/g, '').length < 12) next.number = 'Enter a valid card number'
      if (!card.expiryMonth) next.expiryMonth = 'Month'
      if (!card.expiryYear) next.expiryYear = 'Year'
      if (!/^\d{3,4}$/.test(card.cvv)) next.cvv = 'Enter CVV'
    } else if (method === 'UPI') {
      if (!/^[\w.-]{2,}@[a-zA-Z]{2,}$/.test(upiId)) next.upiId = 'Enter a valid UPI ID, e.g. name@bank'
    } else if (!bankCode) {
      next.bankCode = 'Select your bank'
    }
    if (!acceptFareRules) next.acceptFareRules = 'Please accept to continue'
    setErrors(next)
    return Object.keys(next).length === 0
  }

  const handleSubmit = (e) => {
    e.preventDefault()
    if (!validate()) return
    onSubmit({
      method,
      card:
        method === 'CARD'
          ? { ...card, number: card.number.replace(/\s/g, ''), expiryMonth: Number(card.expiryMonth), expiryYear: Number(card.expiryYear) }
          : undefined,
      upiId: method === 'UPI' ? upiId : undefined,
      bankCode: method === 'NET_BANKING' ? bankCode : undefined,
      acceptFareRules,
    })
  }

  const err = (field) => errors[field] || serverErrors[field] || serverErrors[`card.${field}`]

  return (
    <form onSubmit={handleSubmit} noValidate className={styles.form}>
      <div className={styles.methods} role="tablist" aria-label="Payment method">
        {METHODS.map(({ value, label, icon: Icon }) => (
          <button
            key={value}
            type="button"
            role="tab"
            aria-selected={method === value}
            className={`${styles.method} ${method === value ? styles.methodActive : ''}`}
            onClick={() => setMethod(value)}
          >
            <Icon size={18} aria-hidden />
            {label}
          </button>
        ))}
      </div>

      <div className={styles.panel}>
        {method === 'CARD' && (
          <div className={styles.cardGrid}>
            <TextField
              className={styles.full}
              label="Card number"
              inputMode="numeric"
              autoComplete="cc-number"
              placeholder="1234 5678 9012 3456"
              value={card.number}
              onChange={(e) => setCard({ ...card, number: formatCardNumber(e.target.value) })}
              error={err('number')}
            />
            <TextField
              className={styles.full}
              label="Name on card"
              autoComplete="cc-name"
              value={card.holderName}
              onChange={(e) => setCard({ ...card, holderName: e.target.value.toUpperCase() })}
              error={err('holderName')}
            />
            <SelectField
              label="Expiry month"
              options={MONTHS}
              placeholder="MM"
              value={card.expiryMonth}
              onChange={(e) => setCard({ ...card, expiryMonth: e.target.value })}
              error={err('expiryMonth')}
            />
            <SelectField
              label="Expiry year"
              options={YEARS}
              placeholder="YYYY"
              value={card.expiryYear}
              onChange={(e) => setCard({ ...card, expiryYear: e.target.value })}
              error={err('expiryYear')}
            />
            <TextField
              label="CVV"
              type="password"
              inputMode="numeric"
              autoComplete="cc-csc"
              maxLength={4}
              value={card.cvv}
              onChange={(e) => setCard({ ...card, cvv: e.target.value.replace(/\D/g, '') })}
              error={err('cvv')}
              hint="3 digits on the back, 4 on the front for Amex"
            />
          </div>
        )}

        {method === 'UPI' && (
          <TextField
            label="UPI ID"
            placeholder="yourname@bank"
            value={upiId}
            onChange={(e) => setUpiId(e.target.value.trim())}
            error={err('upiId')}
            hint="You will receive a collect request in your UPI app to approve the payment."
          />
        )}

        {method === 'NET_BANKING' && (
          <SelectField
            label="Select your bank"
            options={NET_BANKING_BANKS}
            placeholder="Choose bank"
            value={bankCode}
            onChange={(e) => setBankCode(e.target.value)}
            error={err('bankCode')}
          />
        )}
      </div>

      <Checkbox
        checked={acceptFareRules}
        onChange={(e) => setAcceptFareRules(e.target.checked)}
        error={err('acceptFareRules')}
        label="I have read and accept the fare rules, the Conditions of Carriage and the dangerous goods policy. I confirm the passenger names match their travel documents."
      />

      <Button type="submit" size="lg" fullWidth loading={submitting} icon={Lock}>
        Pay {formatMoney(amount, currency)} securely
      </Button>
      <p className={styles.secure}>Payments are encrypted. Card details are sent to the payment processor and never stored by us.</p>
    </form>
  )
}
