import { cleanup } from '@testing-library/react'
// Ergänzt Prüfungen wie toBeInTheDocument für die Tests.
import '@testing-library/jest-dom/vitest'
import { afterEach } from 'vitest'

// Räumt nach jedem Test die angezeigte Komponente wieder weg.
afterEach(() => {
  cleanup()
})

// jsdom kennt kein Scrollen. Diese Attrappe verhindert Fehlermeldungen in den Tests.
window.scrollTo = () => {}
