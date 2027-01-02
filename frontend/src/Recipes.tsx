import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { fetchRecipes, type RecipeSummary } from './api/recipes'
import { filterRecipes, type OriginFilter } from './filterRecipes'
import { formatTime } from './formatTime'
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

// So viele Rezepte zeigt die Startansicht, bevor die ganze Liste aufgeklappt wird.
const PREVIEW_COUNT = 2

// Überschrift einer Karte. Bei Push-Rezepten gehört der Wert dazu, mit dem belichtet wurde,
// sonst sähen mehrere Karten gleich aus.
function cardTitle(recipe: RecipeSummary): string {
  const title = `${recipe.film} ${recipe.developer}`
  return recipe.pushStops > 0 ? `${title}, Push auf ISO ${recipe.ei}` : title
}

function Recipes() {
  const [list, setList] = useState<ListState>({ kind: 'loading' })
  // Suchtext und gewählte Herkunft.
  const [search, setSearch] = useState('')
  const [origin, setOrigin] = useState<OriginFilter>('all')
  // Sagt, ob die ganze Liste aufgeklappt ist.
  const [expanded, setExpanded] = useState(false)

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

  // Gekürzt wird nur die Startansicht. Wer sucht oder filtert, sieht alle Treffer.
  const startView = search.trim() === '' && origin === 'all'
  const canExpand = startView && visible.length > PREVIEW_COUNT
  // Die Reihenfolge kommt vom Backend, eigene Rezepte stehen dort oben.
  const shown = canExpand && !expanded ? visible.slice(0, PREVIEW_COUNT) : visible

  return (
    <section aria-label="Rezepte">
      <h1 className={styles.header}>Rezepte</h1>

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
      {shown.length > 0 && (
        <ul className={styles.list}>
          {/* Der key hilft React, die Einträge beim Neuzeichnen wiederzuerkennen. */}
          {shown.map((recipe) => (
            <li key={recipe.id} className={styles.card}>
              {/* Der Link führt zur Detailansicht. Über CSS ist die ganze Karte anklickbar. */}
              <h2 className={styles.title}>
                <Link to={`/rezepte/${recipe.id}`}>{cardTitle(recipe)}</Link>
              </h2>
              <p className={styles.values}>
                <span>{recipe.temperatureC} °C</span>
                <span>
                  {recipe.timeSeconds === null
                    ? 'keine Zeit angegeben'
                    : `${formatTime(recipe.timeSeconds)} min`}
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
      {canExpand && (
        <button
          type="button"
          className={styles.more}
          // aria-expanded sagt auch Vorleseprogrammen, ob die Liste aufgeklappt ist.
          aria-expanded={expanded}
          onClick={() => setExpanded(!expanded)}
        >
          {expanded
            ? 'Weniger anzeigen'
            : `Weitere Rezepte (${visible.length - PREVIEW_COUNT})`}
        </button>
      )}
      {list.kind === 'ok' && (
        <Link to="/rezepte/neu" className={styles.add}>
          + Neues Rezept anlegen
        </Link>
      )}
    </section>
  )
}

export default Recipes
