import { useLayoutEffect, useRef } from 'react'
import { Route, Routes, useMatch } from 'react-router'
import styles from './App.module.css'
import BottomNav from './BottomNav'
import ProtocolView from './ProtocolView'
import RecipeDetailView from './RecipeDetailView'
import Recipes from './Recipes'

function App() {
  // Aus der Adresse ergibt sich, welche Ansicht zu sehen ist.
  const detailOpen = useMatch('/rezepte/:id') !== null
  const protocolOpen = useMatch('/protokoll') !== null
  const listOpen = !detailOpen && !protocolOpen
  // Merkt sich, wie weit die Liste beim Antippen nach unten gescrollt war.
  // useRef hält den Wert, ohne dass eine Änderung neu zeichnet.
  const listScroll = useRef(0)

  // Andere Ansichten beginnen oben. Zurück in der Liste steht man wieder an derselben Stelle.
  useLayoutEffect(() => {
    window.scrollTo(0, listOpen ? listScroll.current : 0)
  }, [listOpen])

  return (
    <div
      onClickCapture={() => {
        if (listOpen) {
          listScroll.current = window.scrollY
        }
      }}
    >
      <main className={styles.page}>
        {/* Die Liste wird nur ausgeblendet und nicht entfernt.
            So bleiben Suchtext, Filter und geladene Rezepte beim Zurückkehren erhalten. */}
        <div hidden={!listOpen}>
          <Recipes />
        </div>

        {/* Routes zeigt je nach Adresse die passende Ansicht. Für alle anderen Adressen kommt nichts hinzu. */}
        <Routes>
          <Route path="/rezepte/:id" element={<RecipeDetailView />} />
          <Route path="/protokoll" element={<ProtocolView />} />
          <Route path="*" element={null} />
        </Routes>
      </main>

      {/* Das Rezept hat laut Wireframe 2 keine Fußleiste, dort führt der Pfeil zurück. */}
      {!detailOpen && <BottomNav />}
    </div>
  )
}

export default App
