import { useEffect, useState } from 'react'
import { fetchHealth, type HealthResponse } from './api/health'
import styles from './App.module.css'
import Recipes from './Recipes'

// Die Statusabfrage hat drei Zustände. Erst wird geladen, dann kommt Antwort oder Fehler.
type BackendState =
  | { kind: 'loading' }
  | { kind: 'ok'; health: HealthResponse }
  | { kind: 'error' }

function App() {
  // useState merkt sich den Zustand. Ändert er sich, zeichnet React die Seite neu.
  const [backend, setBackend] = useState<BackendState>({ kind: 'loading' })

  // useEffect läuft nach dem ersten Anzeigen der Seite und ruft das Backend ab.
  useEffect(() => {
    fetchHealth()
      .then((health) => setBackend({ kind: 'ok', health }))
      .catch(() => setBackend({ kind: 'error' }))
  }, [])

  return (
    <main className={styles.page}>
      <h1>FilmLab</h1>
      <p>Filmentwicklungs-Assistent</p>

      <section aria-label="Backend-Status">
        {backend.kind === 'loading' && (
          <p className={styles.status}>Backend wird abgefragt</p>
        )}
        {backend.kind === 'ok' && (
          <p className={`${styles.status} ${styles.ok}`}>
            Backend erreichbar (Status {backend.health.status}, Dienst{' '}
            {backend.health.service})
          </p>
        )}
        {backend.kind === 'error' && (
          <p className={`${styles.status} ${styles.error}`}>
            Backend nicht erreichbar
          </p>
        )}
      </section>

      {/* Die Rezeptliste liegt in einer eigenen Komponente und lädt ihre Daten selbst. */}
      <Recipes />
    </main>
  )
}

export default App
