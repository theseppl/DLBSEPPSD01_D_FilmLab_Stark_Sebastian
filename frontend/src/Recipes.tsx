import { useEffect, useState, type SyntheticEvent } from 'react'
import { createRecipe, fetchRecipes, type Recipe } from './api/recipes'
import styles from './Recipes.module.css'

// Die Liste hat drei Zustände. Erst wird geladen, dann kommen die Rezepte oder ein Fehler.
type ListState =
  | { kind: 'loading' }
  | { kind: 'ok'; recipes: Recipe[] }
  | { kind: 'error' }

// Höchstlänge des Namens, wie im Backend.
const MAX_NAME_LENGTH = 200

// Macht aus dem Zeitpunkt des Servers (UTC) ein Datum in der Ortszeit des Browsers.
function formatDate(value: string): string {
  return new Date(value).toLocaleString('de-DE', {
    dateStyle: 'short',
    timeStyle: 'short',
  })
}

function Recipes() {
  const [list, setList] = useState<ListState>({ kind: 'loading' })
  // Inhalt des Eingabefelds.
  const [name, setName] = useState('')
  // Merkt sich, ob gerade gespeichert wird und ob das Speichern fehlgeschlagen ist.
  const [saving, setSaving] = useState(false)
  const [saveFailed, setSaveFailed] = useState(false)

  // Holt die Liste vom Server und merkt sich das Ergebnis.
  function loadRecipes() {
    return fetchRecipes()
      .then((recipes) => setList({ kind: 'ok', recipes }))
      .catch(() => setList({ kind: 'error' }))
  }

  // Beim ersten Anzeigen der Seite wird die Liste geladen.
  useEffect(() => {
    loadRecipes()
  }, [])

  // Speichert das Rezept auf dem Server und holt danach die Liste neu.
  async function handleSubmit(event: SyntheticEvent<HTMLFormElement>) {
    // Ohne preventDefault würde der Browser die Seite beim Absenden neu laden.
    event.preventDefault()
    setSaving(true)
    setSaveFailed(false)
    try {
      await createRecipe(name.trim())
      setName('')
      await loadRecipes()
    } catch {
      setSaveFailed(true)
    } finally {
      setSaving(false)
    }
  }

  return (
    <section aria-label="Rezepte" className={styles.recipes}>
      <h2>Rezepte</h2>

      <form onSubmit={handleSubmit} className={styles.form}>
        <label htmlFor="recipe-name">Name des Rezepts</label>
        <input
          id="recipe-name"
          type="text"
          value={name}
          maxLength={MAX_NAME_LENGTH}
          onChange={(event) => setName(event.target.value)}
        />
        {/* Der Knopf ist gesperrt, solange nichts eingegeben ist oder gespeichert wird. */}
        <button type="submit" disabled={saving || name.trim() === ''}>
          Rezept speichern
        </button>
      </form>

      {saveFailed && (
        <p className={styles.error} role="alert">
          Das Rezept konnte nicht gespeichert werden.
        </p>
      )}

      {list.kind === 'loading' && <p>Rezepte werden geladen</p>}
      {list.kind === 'error' && (
        <p className={styles.error}>Rezepte konnten nicht geladen werden</p>
      )}
      {list.kind === 'ok' && list.recipes.length === 0 && (
        <p>Noch keine Rezepte vorhanden</p>
      )}
      {list.kind === 'ok' && list.recipes.length > 0 && (
        <ul className={styles.list}>
          {list.recipes.map((recipe) => (
            <li key={recipe.id}>
              <span>{recipe.name}</span>
              <time className={styles.date} dateTime={recipe.createdAt}>
                {formatDate(recipe.createdAt)}
              </time>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

export default Recipes
