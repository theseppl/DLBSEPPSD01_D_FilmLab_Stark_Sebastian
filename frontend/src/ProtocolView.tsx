import styles from './ProtocolView.module.css'

// Platzhalter für die Protokolle. Speichern und Liste folgen mit F-24 bis F-28.
function ProtocolView() {
  return (
    <section aria-label="Protokolle">
      <h1 className={styles.header}>Protokolle</h1>
      <p>Noch keine Protokolle vorhanden. Das Speichern folgt in einer späteren Version.</p>
    </section>
  )
}

export default ProtocolView
