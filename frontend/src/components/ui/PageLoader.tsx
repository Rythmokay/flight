import Spinner from './Spinner'
import styles from './PageLoader.module.css'

export default function PageLoader({ message = 'Loading' }: { message?: string }) {
  return (
    <div className={styles.wrapper}>
      <Spinner size={32} />
      <p>{message}</p>
    </div>
  )
}
