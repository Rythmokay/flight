import styles from './PageHeader.module.css'

/** Navy title band used at the top of content pages. */
export default function PageHeader({ eyebrow, title, description, children }) {
  return (
    <div className={`${styles.band} no-print`}>
      <div className={`container ${styles.inner}`}>
        <div>
          {eyebrow && <p className={styles.eyebrow}>{eyebrow}</p>}
          <h1 className={styles.title}>{title}</h1>
          {description && <p className={styles.description}>{description}</p>}
        </div>
        {children && <div className={styles.aside}>{children}</div>}
      </div>
    </div>
  )
}
