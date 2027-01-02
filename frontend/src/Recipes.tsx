import { useEffect, useState } from 'react'
import { fetchRecipes, type RecipeSummary } from './api/recipes'
import styles from './Recipes.module.css'

// Die Liste hat drei Zustände. Erst wird geladen, dann kommen die Rezepte oder ein Fehler.
type ListState =
  | { kind: 'loading' }
  | { kind: 'ok'; recipes: RecipeSummary[] }
  | { kind: 'error' }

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

  // Beim ersten Anzeigen der Seite wird die Liste geladen.
  useEffect(() => {
    fetchRecipes()
      .then((recipes) => setList({ kind: 'ok', recipes }))
      .catch(() => setList({ kind: 'error' }))
  }, [])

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
        <ul className={styles.list}>
          {/* Der key hilft React, die Einträge beim Neuzeichnen wiederzuerkennen. */}
          {list.recipes.map((recipe) => (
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
