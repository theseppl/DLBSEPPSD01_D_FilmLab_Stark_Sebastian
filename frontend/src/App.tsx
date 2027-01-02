import { useLayoutEffect, useRef } from 'react'
import { Route, Routes, useMatch } from 'react-router'
import styles from './App.module.css'
import RecipeDetailView from './RecipeDetailView'
import Recipes from './Recipes'

function App() {
  // Ist die Adresse die eines Rezepts, wird statt der Liste das Rezept gezeigt.
  const detailOpen = useMatch('/rezepte/:id') !== null
  // Merkt sich, wie weit die Liste beim Antippen nach unten gescrollt war.
  // useRef hält den Wert, ohne dass eine Änderung neu zeichnet.
  const listScroll = useRef(0)

  // Das Rezept beginnt oben. Zurück in der Liste steht man wieder an derselben Stelle.
  useLayoutEffect(() => {
    window.scrollTo(0, detailOpen ? 0 : listScroll.current)
  }, [detailOpen])

  return (
    <main className={styles.page}>
      {/* Die Liste wird nur ausgeblendet und nicht entfernt.
          So bleiben Suchtext, Filter und geladene Rezepte beim Zurückkehren erhalten. */}
      <div
        hidden={detailOpen}
        onClickCapture={() => {
          listScroll.current = window.scrollY
        }}
      >
        <Recipes />
      </div>

      {/* Routes zeigt je nach Adresse die passende Ansicht. Für alle anderen Adressen kommt nichts hinzu. */}
      <Routes>
        <Route path="/rezepte/:id" element={<RecipeDetailView />} />
        <Route path="*" element={null} />
      </Routes>
    </main>
  )
}

export default App
