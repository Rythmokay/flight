import { useState } from 'react'
import { Eye, EyeOff } from 'lucide-react'
import TextField from '../ui/TextField'
import styles from './PasswordField.module.css'

export default function PasswordField(props) {
  const [visible, setVisible] = useState(false)
  return (
    <div className={styles.wrapper}>
      <TextField {...props} type={visible ? 'text' : 'password'} />
      <button
        type="button"
        className={styles.toggle}
        onClick={() => setVisible((v) => !v)}
        aria-label={visible ? 'Hide password' : 'Show password'}
      >
        {visible ? <EyeOff size={18} /> : <Eye size={18} />}
      </button>
    </div>
  )
}
