import { useLayoutEffect, useRef, useState } from 'react'
import { Route, Routes, useMatch } from 'react-router'
import styles from './App.module.css'
import BottomNav from './BottomNav'
import ProtocolView from './ProtocolView'
import RecipeDetailView from './RecipeDetailView'
import RecipeForm from './RecipeForm'
import Recipes from './Recipes'

function App() {
  // Aus der Adresse ergibt sich, welche Ansicht zu sehen ist.
  // Das Muster /rezepte/:id passt auch auf /rezepte/neu, also auf das Formular.
  const detailOpen = useMatch('/rezepte/:id') !== null
  const protocolOpen = useMatch('/protokoll') !== null
  const listOpen = !detailOpen && !protocolOpen
  // Merkt sich, wie weit die Liste beim Antippen nach unten gescrollt war.
  // useRef hält den Wert, ohne dass eine Änderung neu zeichnet.
  const listScroll = useRef(0)
  // Steigt nach jedem gespeicherten oder gelöschten Rezept. Ein neuer key lässt React die Liste neu aufbauen und laden.
  const [listVersion, setListVersion] = useState(0)
  const reloadList = () => setListVersion(listVersion + 1)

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
          <Recipes key={listVersion} />
        </div>

        {/* Routes zeigt je nach Adresse die passende Ansicht. Für alle anderen Adressen kommt nichts hinzu. */}
        <Routes>
          {/* Die feste Adresse /rezepte/neu hat Vorrang vor dem Muster mit :id. */}
          <Route
            path="/rezepte/neu"
            element={<RecipeForm onSaved={reloadList} />}
          />
          <Route path="/rezepte/:id" element={<RecipeDetailView onDeleted={reloadList} />} />
          <Route path="/protokoll" element={<ProtocolView />} />
          <Route path="*" element={null} />
        </Routes>
      </main>

      {/* Rezept und Formular haben laut Wireframe keine Fußleiste, dort führt der Pfeil zurück. */}
      {!detailOpen && <BottomNav />}
    </div>
  )
}

export default App
