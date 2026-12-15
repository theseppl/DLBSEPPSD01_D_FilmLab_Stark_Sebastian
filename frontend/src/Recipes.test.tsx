import { fireEvent, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Recipe } from './api/recipes'
import Recipes from './Recipes'

// Ein Beispielrezept, wie das Backend es liefert.
const triX: Recipe = {
  id: 1,
  name: 'Tri-X in Rodinal 1+50',
  createdAt: '2026-12-15T20:00:55.795178Z',
}

describe('Recipes', () => {
  // Stellt nach jedem Test das echte fetch wieder her.
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('zeigt die Rezepte vom Server an', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({ ok: true, json: async () => [triX] }),
    )

    render(<Recipes />)

    expect(await screen.findByText('Tri-X in Rodinal 1+50')).toBeInTheDocument()
  })

  it('zeigt einen Hinweis, wenn es noch keine Rezepte gibt', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({ ok: true, json: async () => [] }),
    )

    render(<Recipes />)

    expect(await screen.findByText('Noch keine Rezepte vorhanden')).toBeInTheDocument()
  })

  it('zeigt eine Fehlermeldung, wenn die Liste nicht geladen werden kann', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('offline')))

    render(<Recipes />)

    expect(
      await screen.findByText('Rezepte konnten nicht geladen werden'),
    ).toBeInTheDocument()
  })

  it('sperrt den Speichern-Knopf, solange kein Name eingegeben ist', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({ ok: true, json: async () => [] }),
    )

    render(<Recipes />)

    expect(screen.getByRole('button', { name: 'Rezept speichern' })).toBeDisabled()
    // Wartet, bis die Liste geladen ist, damit der Test sauber endet.
    await screen.findByText('Noch keine Rezepte vorhanden')
  })

  it('speichert ein neues Rezept und zeigt es danach in der Liste', async () => {
    // Die Attrappe verhält sich wie der Server. POST legt ein Rezept an und GET liefert alle angelegten.
    const stored: Recipe[] = []
    const fetchMock = vi.fn(async (_url: string, init?: RequestInit) => {
      if (init?.method === 'POST') {
        const { name } = JSON.parse(String(init.body)) as { name: string }
        const created: Recipe = { id: 2, name, createdAt: '2026-12-15T20:30:00Z' }
        stored.push(created)
        return { ok: true, status: 201, json: async () => created }
      }
      return { ok: true, status: 200, json: async () => [...stored] }
    })
    vi.stubGlobal('fetch', fetchMock)

    render(<Recipes />)

    // Name eintragen und das Formular absenden.
    fireEvent.change(screen.getByLabelText('Name des Rezepts'), {
      target: { value: 'HP5 in ID-11' },
    })
    fireEvent.click(screen.getByRole('button', { name: 'Rezept speichern' }))

    expect(await screen.findByText('HP5 in ID-11')).toBeInTheDocument()
    // Das Frontend muss den Namen als JSON per POST an die richtige Adresse schicken.
    expect(fetchMock).toHaveBeenCalledWith(
      '/api/recipes',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({ name: 'HP5 in ID-11' }),
      }),
    )
  })

  it('zeigt eine Fehlermeldung, wenn das Speichern fehlschlägt', async () => {
    const fetchMock = vi.fn(async (_url: string, init?: RequestInit) => {
      if (init?.method === 'POST') {
        return { ok: false, status: 400 }
      }
      return { ok: true, status: 200, json: async () => [] }
    })
    vi.stubGlobal('fetch', fetchMock)

    render(<Recipes />)

    fireEvent.change(screen.getByLabelText('Name des Rezepts'), {
      target: { value: 'HP5 in ID-11' },
    })
    fireEvent.click(screen.getByRole('button', { name: 'Rezept speichern' }))

    expect(
      await screen.findByText('Das Rezept konnte nicht gespeichert werden.'),
    ).toBeInTheDocument()
  })
})
