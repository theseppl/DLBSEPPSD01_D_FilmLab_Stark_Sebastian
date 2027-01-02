import { fireEvent, render, screen, within } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { RecipeSummary } from './api/recipes'
import Recipes from './Recipes'

// Beispielrezepte, wie das Backend sie liefert.
const ownRecipe: RecipeSummary = {
  id: 1,
  film: 'Kodak TRI-X 400',
  developer: 'Adonal 1+25',
  ei: 400,
  pushStops: 0,
  temperatureC: 20,
  timeSeconds: 420,
  origin: 'own',
}

const pushRecipe: RecipeSummary = {
  id: 2,
  film: 'Kodak TRI-X 400',
  developer: 'D-76',
  ei: 1600,
  pushStops: 2,
  temperatureC: 20,
  timeSeconds: 570,
  origin: 'manufacturer',
}

const manufacturerRecipe: RecipeSummary = {
  ...ownRecipe,
  id: 3,
  developer: 'Adonal 1+50',
  timeSeconds: 840,
  origin: 'manufacturer',
}

// Ersetzt fetch durch eine Attrappe, die die gegebenen Rezepte liefert.
function serveRecipes(recipes: RecipeSummary[]) {
  vi.stubGlobal(
    'fetch',
    vi.fn().mockResolvedValue({ ok: true, json: async () => recipes }),
  )
}

// Zeigt die Liste an. MemoryRouter ersetzt im Test die Adresszeile, sonst gingen die Links nicht.
function renderRecipes() {
  render(
    <MemoryRouter>
      <Recipes />
    </MemoryRouter>,
  )
}

// Wartet auf die Karte mit der gegebenen Überschrift und gibt Abfragen zurück, die nur in ihr suchen.
async function findCard(title: string) {
  const heading = await screen.findByRole('heading', { name: title })
  return within(heading.closest('li')!)
}

describe('Recipes', () => {
  // Stellt nach jedem Test das echte fetch wieder her.
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('zeigt Film, Entwickler, Temperatur und Zeit an', async () => {
    serveRecipes([ownRecipe])

    renderRecipes()

    const card = await findCard('Kodak TRI-X 400 Adonal 1+25')
    expect(card.getByText('20 °C')).toBeInTheDocument()
    expect(card.getByText('7:00 min')).toBeInTheDocument()
  })

  it('kennzeichnet die Herkunft jedes Rezepts', async () => {
    serveRecipes([ownRecipe, pushRecipe])

    renderRecipes()

    const own = await findCard('Kodak TRI-X 400 Adonal 1+25')
    const manufacturer = await findCard('Kodak TRI-X 400 D-76, Push auf ISO 1600')
    expect(own.getByText('Eigene')).toBeInTheDocument()
    expect(manufacturer.getByText('Hersteller')).toBeInTheDocument()
  })

  it('nennt bei Push-Rezepten den Wert der Belichtung', async () => {
    serveRecipes([pushRecipe])

    renderRecipes()

    const card = await findCard('Kodak TRI-X 400 D-76, Push auf ISO 1600')
    expect(card.getByText('9:30 min')).toBeInTheDocument()
  })

  it('zeigt einen Hinweis, wenn die Quelle keine Zeit nennt', async () => {
    serveRecipes([{ ...pushRecipe, timeSeconds: null }])

    renderRecipes()

    const card = await findCard('Kodak TRI-X 400 D-76, Push auf ISO 1600')
    expect(card.getByText('keine Zeit angegeben')).toBeInTheDocument()
  })

  it('verlinkt jede Karte mit der Detailansicht', async () => {
    serveRecipes([ownRecipe])

    renderRecipes()

    expect(
      await screen.findByRole('link', { name: 'Kodak TRI-X 400 Adonal 1+25' }),
    ).toHaveAttribute('href', '/rezepte/1')
  })

  it('schränkt die Liste beim Suchen ein', async () => {
    serveRecipes([ownRecipe, pushRecipe])
    renderRecipes()
    await findCard('Kodak TRI-X 400 Adonal 1+25')

    fireEvent.change(screen.getByLabelText('Suche'), { target: { value: 'd76' } })

    expect(screen.getAllByRole('listitem')).toHaveLength(1)
    expect(
      screen.getByRole('heading', { name: 'Kodak TRI-X 400 D-76, Push auf ISO 1600' }),
    ).toBeInTheDocument()
  })

  it('filtert nach Herkunft und markiert den gewählten Knopf', async () => {
    serveRecipes([ownRecipe, pushRecipe])
    renderRecipes()
    await findCard('Kodak TRI-X 400 Adonal 1+25')
    const ownButton = screen.getByRole('button', { name: 'Eigene' })

    fireEvent.click(ownButton)

    expect(ownButton).toHaveAttribute('aria-pressed', 'true')
    expect(screen.getAllByRole('listitem')).toHaveLength(1)
    expect(
      screen.getByRole('heading', { name: 'Kodak TRI-X 400 Adonal 1+25' }),
    ).toBeInTheDocument()

    // Mit "Alle" erscheinen wieder beide Rezepte.
    fireEvent.click(screen.getByRole('button', { name: 'Alle' }))
    expect(screen.getAllByRole('listitem')).toHaveLength(2)
  })

  it('zeigt zunächst zwei Rezepte und klappt die ganze Liste auf und zu', async () => {
    serveRecipes([ownRecipe, manufacturerRecipe, pushRecipe])
    renderRecipes()
    await findCard('Kodak TRI-X 400 Adonal 1+25')
    expect(screen.getAllByRole('listitem')).toHaveLength(2)

    fireEvent.click(screen.getByRole('button', { name: 'Weitere Rezepte (1)' }))
    expect(screen.getAllByRole('listitem')).toHaveLength(3)

    fireEvent.click(screen.getByRole('button', { name: 'Weniger anzeigen' }))
    expect(screen.getAllByRole('listitem')).toHaveLength(2)
  })

  it('zeigt beim Suchen alle Treffer ohne Knopf zum Aufklappen', async () => {
    serveRecipes([ownRecipe, manufacturerRecipe, pushRecipe])
    renderRecipes()
    await findCard('Kodak TRI-X 400 Adonal 1+25')

    fireEvent.change(screen.getByLabelText('Suche'), { target: { value: 'tri-x' } })

    expect(screen.getAllByRole('listitem')).toHaveLength(3)
    expect(screen.queryByRole('button', { name: /Weitere Rezepte/ })).not.toBeInTheDocument()
  })

  it('zeigt einen Hinweis, wenn die Suche nichts findet', async () => {
    serveRecipes([ownRecipe])
    renderRecipes()
    await findCard('Kodak TRI-X 400 Adonal 1+25')

    fireEvent.change(screen.getByLabelText('Suche'), { target: { value: 'delta' } })

    expect(screen.getByText('Keine Rezepte gefunden')).toBeInTheDocument()
    expect(screen.queryByRole('listitem')).not.toBeInTheDocument()
  })

  it('zeigt einen Hinweis, wenn es noch keine Rezepte gibt', async () => {
    serveRecipes([])

    renderRecipes()

    expect(await screen.findByText('Noch keine Rezepte vorhanden')).toBeInTheDocument()
  })

  it('zeigt eine Fehlermeldung, wenn die Liste nicht geladen werden kann', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('offline')))

    renderRecipes()

    expect(
      await screen.findByText('Rezepte konnten nicht geladen werden'),
    ).toBeInTheDocument()
  })
})
