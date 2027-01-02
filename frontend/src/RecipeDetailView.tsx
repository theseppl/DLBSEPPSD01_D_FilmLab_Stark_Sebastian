import { useEffect, useState, type ReactNode } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { deleteRecipe, fetchRecipe, type RecipeDetail } from './api/recipes'
import { formatTime } from './formatTime'
import styles from './RecipeDetailView.module.css'

// Vier Zustände. Laden, Rezept vorhanden, Nummer unbekannt oder Fehler.
type DetailState =
  | { kind: 'loading' }
  | { kind: 'ok'; recipe: RecipeDetail }
  | { kind: 'missing' }
  | { kind: 'error' }

// Filmname mit Empfindlichkeit. Bei Push-Rezepten steht dabei, mit welchem Wert belichtet wurde.
function filmText(recipe: RecipeDetail): string {
  const parts = [recipe.film]
  if (recipe.iso !== null) {
    parts.push(`ISO ${recipe.iso}`)
  }
  if (recipe.pushStops > 0) {
    parts.push(`Push auf ISO ${recipe.ei}`)
  }
  return parts.join(', ')
}

// Fixierzeit als einzelne Zeit oder als Bereich.
function fixingTime(from: number | null, to: number | null): string {
  if (from === null || to === null) {
    return 'keine Zeit angegeben'
  }
  return from === to
    ? `${formatTime(from)} min`
    : `${formatTime(from)} bis ${formatTime(to)} min`
}

// Eine Zeile der Ansicht mit Bezeichnung links und Wert rechts.
function Row({ label, children }: { label: string; children: ReactNode }) {
  return (
    <div className={styles.row}>
      <dt>{label}</dt>
      <dd>{children}</dd>
    </div>
  )
}

// Löschen in zwei Schritten. Der erste Knopf stellt nur die Sicherheitsfrage.
function DeleteRecipe({ id, onDeleted }: { id: number; onDeleted: () => void }) {
  const navigate = useNavigate()
  const [asking, setAsking] = useState(false)
  const [deleting, setDeleting] = useState(false)
  const [failed, setFailed] = useState(false)

  async function remove() {
    setDeleting(true)
    setFailed(false)
    try {
      await deleteRecipe(id)
      onDeleted()
      navigate('/', { replace: true })
    } catch {
      setFailed(true)
      setDeleting(false)
    }
  }

  if (!asking) {
    return (
      <button type="button" className={styles.delete} onClick={() => setAsking(true)}>
        Rezept löschen
      </button>
    )
  }

  return (
    <div className={styles.confirm} role="group" aria-labelledby="delete-question">
      <p id="delete-question">Rezept wirklich löschen? Das lässt sich nicht rückgängig machen.</p>
      {/* Der Fokus liegt auf Abbrechen, damit die Eingabetaste nicht versehentlich löscht. */}
      <button type="button" autoFocus onClick={() => setAsking(false)}>
        Abbrechen
      </button>
      <button type="button" className={styles.confirmDelete} onClick={remove} disabled={deleting}>
        Ja, löschen
      </button>
      {failed && (
        <p className={styles.error} role="alert">
          Rezept konnte nicht gelöscht werden
        </p>
      )}
    </div>
  )
}

// onDeleted sagt der App, dass die Liste neu geladen werden muss.
function RecipeDetailView({ onDeleted }: { onDeleted: () => void }) {
  // Die Nummer des Rezepts steht in der Adresse, zum Beispiel /rezepte/5.
  const { id } = useParams()
  const [state, setState] = useState<DetailState>({ kind: 'loading' })

  useEffect(() => {
    // Wird die Ansicht vor der Antwort verlassen, wird die Antwort verworfen.
    let active = true
    fetchRecipe(id!)
      .then((recipe) => {
        if (active) {
          setState(recipe ? { kind: 'ok', recipe } : { kind: 'missing' })
        }
      })
      .catch(() => {
        if (active) {
          setState({ kind: 'error' })
        }
      })
    return () => {
      active = false
    }
  }, [id])

  return (
    <article>
      {/* Kopfzeile wie im Wireframe mit Zurück-Pfeil und Überschrift. */}
      <header className={styles.header}>
        <Link to="/" className={styles.back} aria-label="Zurück zur Liste">
          ‹
        </Link>
        <h1>{state.kind === 'ok' ? state.recipe.title : 'Rezept'}</h1>
      </header>

      {state.kind === 'loading' && <p>Rezept wird geladen</p>}
      {state.kind === 'missing' && <p>Rezept nicht gefunden</p>}
      {state.kind === 'error' && (
        <p className={styles.error}>Rezept konnte nicht geladen werden</p>
      )}
      {state.kind === 'ok' && (
        <>
          <Content recipe={state.recipe} />
          {/* Herstellerrezepte sind geschützt, deshalb gibt es den Knopf nur bei eigenen. */}
          {state.recipe.origin === 'own' && (
            <DeleteRecipe id={state.recipe.id} onDeleted={onDeleted} />
          )}
        </>
      )}
    </article>
  )
}

// Die Zeilen der Ansicht nach Wireframe 2.
function Content({ recipe }: { recipe: RecipeDetail }) {
  return (
    <dl className={styles.list}>
      <Row label="Film">{filmText(recipe)}</Row>
      <Row label="Entwickler">{recipe.developer}</Row>
      <Row label={`Grundzeit bei ${recipe.temperatureC} °C`}>
        {recipe.timeSeconds === null
          ? 'keine Zeit angegeben'
          : `${formatTime(recipe.timeSeconds)} min`}
      </Row>
      {/* Nur wenige Rezepte haben einen Faktor k. Ohne ihn entfällt die Zeile. */}
      {recipe.temperatureFactor !== null && (
        <Row label="Temperaturfaktor k">
          {recipe.temperatureFactorAssumed && (
            <span className={styles.assumption}>Annahme</span>
          )}
          {recipe.temperatureFactor.toLocaleString('de-DE')}
        </Row>
      )}
      <Row label="Kippschema">{recipe.agitation}</Row>
      <Row label="Fixierer">
        {recipe.fixer.name},{' '}
        {fixingTime(recipe.fixer.secondsFrom, recipe.fixer.secondsTo)}
      </Row>
      <Row label="Quelle">
        {recipe.origin === 'own' ? 'eigenes Rezept' : 'Hersteller'}
      </Row>
    </dl>
  )
}

export default RecipeDetailView
