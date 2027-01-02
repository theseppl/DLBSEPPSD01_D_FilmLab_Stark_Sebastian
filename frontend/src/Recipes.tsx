import { useEffect, useState } from 'react'
import { fetchRecipes, type RecipeSummary } from './api/recipes'
import { filterRecipes, type OriginFilter } from './filterRecipes'
import styles from './Recipes.module.css'

// Die Liste hat drei Zustände. Erst wird geladen, dann kommen die Rezepte oder ein Fehler.
type ListState =
  | { kind: 'loading' }
  | { kind: 'ok'; recipes: RecipeSummary[] }
  | { kind: 'error' }

// Die drei Filterknöpfe in der Reihenfolge des Wireframes.
const ORIGIN_FILTERS: { value: OriginFilter; label: string }[] = [
  { value: 'all', label: 'Alle' },
  { value: 'own', label: 'Eigene' },
  { value: 'manufacturer', label: 'Hersteller' },
]

// Macht aus Sekunden die übliche Schreibweise, zum Beispiel 405 zu "6:45 min".
function formatTime(seconds: number): string {
  const minutes = Math.floor(seconds / 60)
  const rest = String(seconds % 60).padStart(2, '0')
  return `${minutes}:${rest} min`
}

// Überschrift einer Karte. Bei Push-Rezepten gehört der Belichtungsindex dazu,
// sonst sähen mehrere Karten gleich aus.
function cardTitle(recipe: RecipeSummary): string {
  const title = `${recipe.film} ${recipe.developer}`
  return recipe.pushStops > 0 ? `${title}, EI ${recipe.ei}` : title
}

function Recipes() {
  const [list, setList] = useState<ListState>({ kind: 'loading' })
  // Suchtext und gewählte Herkunft.
  const [search, setSearch] = useState('')
  const [origin, setOrigin] = useState<OriginFilter>('all')

  // Beim ersten Anzeigen der Seite wird die Liste geladen.
  useEffect(() => {
    fetchRecipes()
      .then((recipes) => setList({ kind: 'ok', recipes }))
      .catch(() => setList({ kind: 'error' }))
  }, [])

  // Die sichtbaren Rezepte werden bei jedem Zeichnen aus Liste, Suchtext und Filter berechnet.
  // Sie brauchen deshalb keinen eigenen Zustand.
  const visible =
    list.kind === 'ok' ? filterRecipes(list.recipes, search, origin) : []

  return (
    <section aria-label="Rezepte" className={styles.recipes}>
      <h2>Rezepte</h2>

      {list.kind === 'loading' && <p>Rezepte werden geladen</p>}
      {list.kind === 'error' && (
        <p className={styles.error}>Rezepte konnten nicht geladen werden</p>
      )}
      {list.kind === 'ok' && list.recipes.length === 0 && (
        <p>Noch keine Rezepte vorhanden</p>
      )}
      {list.kind === 'ok' && list.recipes.length > 0 && (
        <>
          <label className={styles.search}>
            Suche
            <input
              type="search"
              placeholder="Film oder Entwickler"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
            />
          </label>

          {/* aria-pressed sagt auch Vorleseprogrammen, welcher Knopf gewählt ist. */}
          <div className={styles.filters} role="group" aria-label="Herkunft">
            {ORIGIN_FILTERS.map((filter) => (
              <button
                key={filter.value}
                type="button"
                aria-pressed={origin === filter.value}
                onClick={() => setOrigin(filter.value)}
              >
                {filter.label}
              </button>
            ))}
          </div>

          {visible.length === 0 && <p>Keine Rezepte gefunden</p>}
        </>
      )}
      {visible.length > 0 && (
        <ul className={styles.list}>
          {/* Der key hilft React, die Einträge beim Neuzeichnen wiederzuerkennen. */}
          {visible.map((recipe) => (
            <li key={recipe.id} className={styles.card}>
              <h3 className={styles.title}>{cardTitle(recipe)}</h3>
              <p className={styles.values}>
                <span>{recipe.temperatureC} °C</span>
                <span>
                  {recipe.timeSeconds === null
                    ? 'keine Zeit angegeben'
                    : formatTime(recipe.timeSeconds)}
                </span>
              </p>
              <span
                className={
                  recipe.origin === 'own'
                    ? `${styles.origin} ${styles.own}`
                    : styles.origin
                }
              >
                {recipe.origin === 'own' ? 'Eigene' : 'Hersteller'}
              </span>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

export default Recipes
