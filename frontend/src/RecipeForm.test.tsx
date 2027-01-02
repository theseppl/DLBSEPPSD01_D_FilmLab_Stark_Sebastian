import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { RecipeOptions } from './api/recipes'
import RecipeForm from './RecipeForm'

// Kleine Auswahllisten, wie das Backend sie liefert.
const options: RecipeOptions = {
  films: [{ id: 'F-TRIX400', label: 'Kodak TRI-X 400' }],
  developers: [{ id: 'C-ADONAL', label: 'ADOX Adonal' }],
  agitationSchemes: [{ id: 'K-EIGEN-30-60', label: 'alle 60 s kippen' }],
  fixers: [{ id: 'C-ADOFIX-PLUS', label: 'ADOX Adofix Plus' }],
}

// Attrappe für fetch. GET liefert die Auswahllisten, POST die gegebene Antwort.
function serve(postStatus: number, postBody: unknown) {
  const fetchMock = vi.fn(async (_url: string, init?: RequestInit) => {
    const status = init?.method === 'POST' ? postStatus : 200
    const body = init?.method === 'POST' ? postBody : options
    return { ok: status < 300, status, json: async () => body }
  })
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

// Zeigt das Formular unter /rezepte/neu. Die zweite Route steht für die Detailansicht nach dem Speichern.
function renderForm() {
  const onSaved = vi.fn()
  render(
    <MemoryRouter initialEntries={['/rezepte/neu']}>
      <Routes>
        <Route path="/rezepte/neu" element={<RecipeForm onSaved={onSaved} />} />
        <Route path="/rezepte/:id" element={<p>Rezept angelegt</p>} />
      </Routes>
    </MemoryRouter>,
  )
  return onSaved
}

// Wählt Film und Entwickler und füllt die beiden leeren Textfelder.
async function fillIn() {
  fireEvent.change(await screen.findByLabelText('Film'), { target: { value: 'F-TRIX400' } })
  fireEvent.change(screen.getByLabelText('Entwickler'), { target: { value: 'C-ADONAL' } })
  fireEvent.change(screen.getByLabelText('Verdünnung'), { target: { value: '1+50' } })
  fireEvent.change(screen.getByLabelText('Grundzeit 20 °C in min'), { target: { value: '14:00' } })
}

describe('RecipeForm', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('belegt Kippschema und Fixierer mit dem eigenen Standard vor', async () => {
    serve(201, { id: 7 })

    renderForm()

    expect(await screen.findByLabelText('Kippschema')).toHaveValue('K-EIGEN-30-60')
    expect(screen.getByLabelText('Fixierer')).toHaveValue('C-ADOFIX-PLUS')
    expect(screen.getByLabelText('Verdünnung Fixierer')).toHaveValue('1+5')
    expect(screen.getByLabelText('Fixierzeit in min')).toHaveValue('3:00')
    expect(screen.getByText('eigenes Rezept')).toBeInTheDocument()
  })

  it('schickt die Eingaben ab und zeigt danach das neue Rezept', async () => {
    const fetchMock = serve(201, { id: 7 })
    const onSaved = renderForm()
    await fillIn()

    fireEvent.click(screen.getByRole('button', { name: 'Speichern' }))

    expect(await screen.findByText('Rezept angelegt')).toBeInTheDocument()
    expect(onSaved).toHaveBeenCalledOnce()
    const [url, init] = fetchMock.mock.calls[1]
    expect(url).toBe('/api/recipes')
    expect(JSON.parse(init!.body as string)).toMatchObject({
      filmId: 'F-TRIX400',
      developerId: 'C-ADONAL',
      dilution: '1+50',
      time: '14:00',
    })
  })

  it('zeigt die Meldungen des Backends am Feld und behält die Eingaben', async () => {
    serve(400, { errors: { time: 'Bitte in Minuten und Sekunden angeben, zum Beispiel 7:00.' } })
    const onSaved = renderForm()
    await fillIn()

    fireEvent.click(screen.getByRole('button', { name: 'Speichern' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Bitte prüfe die markierten Felder')
    const time = screen.getByLabelText('Grundzeit 20 °C in min')
    expect(time).toHaveAttribute('aria-invalid', 'true')
    expect(time).toHaveAccessibleDescription('Bitte in Minuten und Sekunden angeben, zum Beispiel 7:00.')
    expect(time).toHaveValue('14:00')
    expect(onSaved).not.toHaveBeenCalled()
  })

  it('meldet, wenn das Speichern scheitert', async () => {
    serve(500, {})
    renderForm()
    await fillIn()

    fireEvent.click(screen.getByRole('button', { name: 'Speichern' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Rezept konnte nicht gespeichert werden')
    expect(screen.getByRole('button', { name: 'Speichern' })).toBeEnabled()
  })
})
