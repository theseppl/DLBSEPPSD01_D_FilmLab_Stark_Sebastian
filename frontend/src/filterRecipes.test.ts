import { describe, expect, it } from 'vitest'
import type { RecipeSummary } from './api/recipes'
import { filterRecipes } from './filterRecipes'

// Baut ein Rezept mit den Angaben, die für Suche und Filter wichtig sind.
function recipe(
  id: number,
  film: string,
  developer: string,
  origin: RecipeSummary['origin'] = 'manufacturer',
): RecipeSummary {
  return { id, film, developer, origin, ei: 400, pushStops: 0, temperatureC: 20, timeSeconds: 420 }
}

const recipes = [
  recipe(1, 'Kodak TRI-X 400', 'Adonal 1+25', 'own'),
  recipe(2, 'Kodak TRI-X 400', 'D-76'),
  recipe(3, 'Ilford HP5 Plus', 'Adonal 1+25'),
]

// Gibt nur die Nummern der Treffer zurück, damit die Erwartungen kurz bleiben.
function ids(search: string, origin: Parameters<typeof filterRecipes>[2] = 'all') {
  return filterRecipes(recipes, search, origin).map((hit) => hit.id)
}

describe('filterRecipes', () => {
  it('zeigt ohne Suchtext alle Rezepte in gleicher Reihenfolge', () => {
    expect(ids('')).toEqual([1, 2, 3])
    expect(ids('   ')).toEqual([1, 2, 3])
  })

  it('findet nach Film, Groß- und Kleinschreibung zählt nicht', () => {
    expect(ids('hp5')).toEqual([3])
    expect(ids('KODAK')).toEqual([1, 2])
  })

  it('findet nach Entwickler', () => {
    expect(ids('adonal')).toEqual([1, 3])
  })

  it('ignoriert Bindestriche', () => {
    expect(ids('trix')).toEqual([1, 2])
    expect(ids('d76')).toEqual([2])
  })

  it('verlangt bei mehreren Wörtern jedes davon', () => {
    expect(ids('tri-x adonal')).toEqual([1])
  })

  it('filtert nach Herkunft', () => {
    expect(ids('', 'own')).toEqual([1])
    expect(ids('', 'manufacturer')).toEqual([2, 3])
  })

  it('verbindet Suche und Filter', () => {
    expect(ids('adonal', 'manufacturer')).toEqual([3])
  })

  it('liefert eine leere Liste ohne Treffer', () => {
    expect(ids('delta')).toEqual([])
  })
})
