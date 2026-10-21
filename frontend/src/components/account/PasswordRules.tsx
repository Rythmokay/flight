import { Check, Circle } from 'lucide-react'
import { PASSWORD_RULES } from '../../utils/passwordRules'
import styles from './PasswordRules.module.css'

interface PasswordRulesProps {
  password: string
}

export default function PasswordRules({ password }: PasswordRulesProps) {
  return (
    <ul className={styles.rules}>
      {PASSWORD_RULES.map((rule) => {
        const met = rule.isMet(password)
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
