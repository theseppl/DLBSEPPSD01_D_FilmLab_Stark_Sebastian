import { NavLink } from 'react-router'
import styles from './BottomNav.module.css'

// Fußleiste nach Wireframe 1. NavLink setzt beim aktuellen Bereich selbst aria-current="page".
function BottomNav() {
  return (
    <nav className={styles.nav} aria-label="Bereiche">
      {/* end sorgt dafür, dass "/" nicht auch bei "/protokoll" als aktuell gilt. */}
      <NavLink to="/" end>
        {/* Die Symbole sind Schmuck. Vorleseprogramme lesen nur den Text darunter. */}
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <path d="M4 6h16M4 12h16M4 18h16" />
        </svg>
        Rezepte
      </NavLink>
      <NavLink to="/protokoll">
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <circle cx="12" cy="12" r="9" />
          <path d="M12 7v5h4" />
        </svg>
        Protokoll
      </NavLink>
    </nav>
  )
}

export default BottomNav
