import { fireEvent, render, screen, within } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { RecipeDetail } from './api/recipes'
import RecipeDetailView from './RecipeDetailView'

// Beispielrezept, wie das Backend es liefert.
const recipe: RecipeDetail = {
  id: 2,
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
  agitation: '30 s ständig, dann alle 60 s dreimal kippen und aufklopfen',
  fixer: { name: 'Adofix Plus 1+5', secondsFrom: 180, secondsTo: 180 },
}

// Ersetzt fetch durch eine Attrappe mit dem gegebenen Status und Inhalt.
function serve(status: number, body?: RecipeDetail) {
  const fetchMock = vi.fn().mockResolvedValue({
    ok: status === 200,
    status,
    json: async () => body,
  })
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

// Zeigt die Ansicht so an, als stünde /rezepte/2 in der Adresszeile.
function renderDetail() {
  const onDeleted = vi.fn()
  render(
    <MemoryRouter initialEntries={['/rezepte/2']}>
      <Routes>
        <Route path="/rezepte/:id" element={<RecipeDetailView onDeleted={onDeleted} />} />
        {/* Steht für die Liste, zu der die Ansicht nach dem Löschen zurückkehrt. */}
        <Route path="/" element={<p>Zur Liste gewechselt</p>} />
      </Routes>
    </MemoryRouter>,
  )
  return onDeleted
}

// Wartet auf die Zeile mit der gegebenen Bezeichnung und sucht nur darin.
async function findRow(label: string) {
  const term = await screen.findByText(label)
  return within(term.closest('div')!)
}

// Liest den Wert einer Zeile als zusammenhängenden Text.
async function valueOf(label: string) {
  const term = await screen.findByText(label)
  return term.nextElementSibling!
}

describe('RecipeDetailView', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('lädt das Rezept mit der Nummer aus der Adresse', async () => {
    const fetchMock = serve(200, recipe)

    renderDetail()

    expect(
      await screen.findByRole('heading', { name: 'TRI-X 400 / Adonal 1+25' }),
    ).toBeInTheDocument()
    expect(fetchMock).toHaveBeenCalledWith('/api/recipes/2')
  })

  it('zeigt die Zeilen aus dem Wireframe', async () => {
    serve(200, recipe)

    renderDetail()

    expect(await valueOf('Film')).toHaveTextContent('Kodak TRI-X 400, ISO 400')
    expect(await valueOf('Entwickler')).toHaveTextContent('ADOX Adonal 1+25')
    expect(await valueOf('Grundzeit bei 20 °C')).toHaveTextContent('7:00 min')
    expect(await valueOf('Temperaturfaktor k')).toHaveTextContent('1,8')
    expect(await valueOf('Kippschema')).toHaveTextContent(
      '30 s ständig, dann alle 60 s dreimal kippen und aufklopfen',
    )
    expect(await valueOf('Fixierer')).toHaveTextContent('Adofix Plus 1+5, 3:00 min')
    expect(await valueOf('Quelle')).toHaveTextContent('eigenes Rezept')
  })

  it('kennzeichnet einen geschätzten Faktor als Annahme', async () => {
    serve(200, recipe)

    renderDetail()

    expect((await findRow('Temperaturfaktor k')).getByText('Annahme')).toBeInTheDocument()
  })

  it('nennt beim Push-Rezept den Wert der Belichtung und den Bereich der Fixierzeit', async () => {
    serve(200, {
      ...recipe,
      origin: 'manufacturer',
      pushStops: 2,
      ei: 1600,
      fixer: { name: 'Adofix Plus 1+5', secondsFrom: 180, secondsTo: 300 },
    })

    renderDetail()

    expect(await valueOf('Film')).toHaveTextContent('Kodak TRI-X 400, ISO 400, Push auf ISO 1600')
    expect(await valueOf('Fixierer')).toHaveTextContent('3:00 bis 5:00 min')
    expect(await valueOf('Quelle')).toHaveTextContent('Hersteller')
  })

  it('lässt die Zeile für k ohne Faktor weg', async () => {
    serve(200, { ...recipe, temperatureFactor: null, temperatureFactorAssumed: false })

    renderDetail()

    await screen.findByText('Film')
    expect(screen.queryByText('Temperaturfaktor k')).not.toBeInTheDocument()
  })

  it('meldet eine unbekannte Nummer', async () => {
    serve(404)

    renderDetail()

    expect(await screen.findByText('Rezept nicht gefunden')).toBeInTheDocument()
  })

  it('zeigt eine Fehlermeldung, wenn das Laden scheitert', async () => {
    serve(500)

    renderDetail()

    expect(await screen.findByText('Rezept konnte nicht geladen werden')).toBeInTheDocument()
  })

  it('bietet das Löschen nur bei eigenen Rezepten an', async () => {
    serve(200, { ...recipe, origin: 'manufacturer' })

    renderDetail()

    await screen.findByText('Film')
    expect(screen.queryByRole('button', { name: 'Rezept löschen' })).not.toBeInTheDocument()
  })

  it('löscht erst nach der Sicherheitsfrage', async () => {
    const fetchMock = serve(200, recipe)
    const onDeleted = renderDetail()

    fireEvent.click(await screen.findByRole('button', { name: 'Rezept löschen' }))
    // Nach dem ersten Knopf ist noch nichts gelöscht.
    expect(fetchMock).toHaveBeenCalledTimes(1)

    fireEvent.click(screen.getByRole('button', { name: 'Ja, löschen' }))

    expect(await screen.findByText('Zur Liste gewechselt')).toBeInTheDocument()
    expect(fetchMock).toHaveBeenLastCalledWith('/api/recipes/2', { method: 'DELETE' })
    expect(onDeleted).toHaveBeenCalledOnce()
  })

  it('behält das Rezept bei Abbrechen', async () => {
    const fetchMock = serve(200, recipe)
    renderDetail()
    fireEvent.click(await screen.findByRole('button', { name: 'Rezept löschen' }))

    fireEvent.click(screen.getByRole('button', { name: 'Abbrechen' }))

    expect(screen.getByRole('button', { name: 'Rezept löschen' })).toBeInTheDocument()
    expect(fetchMock).toHaveBeenCalledTimes(1)
  })

  it('meldet, wenn das Löschen scheitert', async () => {
    const fetchMock = serve(200, recipe)
    const onDeleted = renderDetail()
    fireEvent.click(await screen.findByRole('button', { name: 'Rezept löschen' }))
    fetchMock.mockResolvedValueOnce({ ok: false, status: 500 })

    fireEvent.click(screen.getByRole('button', { name: 'Ja, löschen' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Rezept konnte nicht gelöscht werden')
    expect(onDeleted).not.toHaveBeenCalled()
  })
})
