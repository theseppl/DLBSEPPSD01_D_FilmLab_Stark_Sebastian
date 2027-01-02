import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App'

// Ein Eintrag der Liste und das zugehörige Rezept, wie das Backend sie liefert.
const summary = {
  id: 1,
  film: 'Kodak TRI-X 400',
  developer: 'Adonal 1+25',
  ei: 400,
  pushStops: 0,
  temperatureC: 20,
  timeSeconds: 420,
  origin: 'own',
}
const detail = {
  id: 1,
  origin: 'own',
  title: 'TRI-X 400 / Adonal 1+25',
  film: 'Kodak TRI-X 400',
  iso: 400,
  developer: 'ADOX Adonal 1+25',
  pushStops: 0,
  ei: 400,
  temperatureC: 20,
  timeSeconds: 420,
  temperatureFactor: 1.8,
  temperatureFactorAssumed: true,
  agitation: 'alle 60 s kippen',
  fixer: { name: 'Adofix Plus 1+5', secondsFrom: 180, secondsTo: 180 },
}

// Zeigt die ganze Anwendung an. MemoryRouter ersetzt im Test die Adresszeile des Browsers.
function renderApp() {
  // Die Attrappe für fetch antwortet je nach Adresse mit der Liste oder dem Rezept.
  vi.stubGlobal(
    'fetch',
    vi.fn(async (url: string) => ({
      ok: true,
      status: 200,
      json: async () => (url === '/api/recipes' ? [summary] : detail),
    })),
  )
  render(
    <MemoryRouter>
      <App />
    </MemoryRouter>,
  )
}

describe('App', () => {
  // Stellt nach jedem Test das echte fetch wieder her.
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('zeigt die Rezeptliste als Startseite', async () => {
    renderApp()

    expect(screen.getByRole('heading', { name: 'Rezepte' })).toBeInTheDocument()
    expect(
      await screen.findByRole('link', { name: 'Kodak TRI-X 400 Adonal 1+25' }),
    ).toBeInTheDocument()
  })

  it('öffnet ein Rezept und kehrt mit unverändertem Suchtext zur Liste zurück', async () => {
    renderApp()
    const search = await screen.findByLabelText('Suche')
    fireEvent.change(search, { target: { value: 'adonal' } })

    fireEvent.click(screen.getByRole('link', { name: 'Kodak TRI-X 400 Adonal 1+25' }))

    // Das Rezept erscheint, die Liste ist ausgeblendet.
    expect(
      await screen.findByRole('heading', { name: 'TRI-X 400 / Adonal 1+25' }),
    ).toBeInTheDocument()
    expect(search).not.toBeVisible()

    fireEvent.click(screen.getByRole('link', { name: 'Zurück zur Liste' }))

    expect(search).toBeVisible()
    expect(search).toHaveValue('adonal')
  })

  it('wechselt über die Fußleiste zu den Protokollen und zurück', async () => {
    renderApp()
    const search = await screen.findByLabelText('Suche')
    fireEvent.change(search, { target: { value: 'adonal' } })

    fireEvent.click(screen.getByRole('link', { name: 'Protokoll' }))

    expect(screen.getByRole('heading', { name: 'Protokolle' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Protokoll' })).toHaveAttribute('aria-current', 'page')
    expect(search).not.toBeVisible()

    fireEvent.click(screen.getByRole('link', { name: 'Rezepte' }))

    expect(search).toBeVisible()
    expect(search).toHaveValue('adonal')
  })

  it('öffnet aus der Liste das Formular ohne Fußleiste', async () => {
    renderApp()

    fireEvent.click(await screen.findByRole('link', { name: '+ Neues Rezept anlegen' }))

    expect(screen.getByRole('heading', { name: 'Neues Rezept' })).toBeInTheDocument()
    expect(screen.queryByRole('navigation')).not.toBeInTheDocument()
  })

  it('zeigt im Rezept keine Fußleiste', async () => {
    renderApp()

    fireEvent.click(await screen.findByRole('link', { name: 'Kodak TRI-X 400 Adonal 1+25' }))

    expect(screen.queryByRole('navigation')).not.toBeInTheDocument()
  })
})
