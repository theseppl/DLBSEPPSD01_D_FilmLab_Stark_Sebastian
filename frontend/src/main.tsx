import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { HashRouter } from 'react-router'
import './index.css'
import App from './App.tsx'

// Hängt die React-Anwendung in das div mit der id "root" aus index.html ein.
// Der HashRouter merkt sich die Ansicht hinter dem Zeichen # in der Adresse, zum Beispiel /#/rezepte/5.
// Der Server bekommt diesen Teil nicht zu sehen und muss deshalb nicht angepasst werden.
createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <HashRouter>
      <App />
    </HashRouter>
  </StrictMode>,
)
