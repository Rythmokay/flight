import { Check, Circle } from 'lucide-react'
import { PASSWORD_RULES } from '../../utils/passwordRules'
import styles from './PasswordRules.module.css'

export default function PasswordRules({ password }) {
  return (
    <ul className={styles.rules}>
      {PASSWORD_RULES.map((rule) => {
        const met = rule.test(password)
        return (
          <li key={rule.label} className={met ? styles.met : undefined}>
            {met ? <Check size={14} aria-hidden /> : <Circle size={14} aria-hidden />}
            {rule.label}
          </li>
        )
      })}
    </ul>
  )
}
