import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import {
  createRecipe,
  fetchRecipeOptions,
  type Choice,
  type InputErrors,
  type RecipeInput,
  type RecipeOptions,
} from './api/recipes'
import styles from './RecipeForm.module.css'

// Zu Beginn sind Kippschema und Fixierer mit dem eigenen Standardablauf vorbelegt.
const START_VALUES: RecipeInput = {
  filmId: '',
  developerId: '',
  dilution: '',
  time: '',
  temperatureFactor: '',
  agitationSchemeId: 'K-EIGEN-30-60',
  fixerId: 'C-ADOFIX-PLUS',
  fixerDilution: '1+5',
  fixTime: '3:00',
}

// Laden der Auswahllisten. Erst danach erscheint das Formular.
type OptionsState =
  | { kind: 'loading' }
  | { kind: 'ok'; options: RecipeOptions }
  | { kind: 'error' }

// onSaved sagt der App, dass die Liste neu geladen werden muss.
function RecipeForm({ onSaved }: { onSaved: () => void }) {
  const [state, setState] = useState<OptionsState>({ kind: 'loading' })

  useEffect(() => {
    let active = true
    fetchRecipeOptions()
      .then((options) => {
        if (active) {
          setState({ kind: 'ok', options })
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
  }, [])

  return (
    <section aria-labelledby="form-title">
      {/* Kopfzeile wie in Wireframe 2b. */}
      <header className={styles.header}>
        <Link to="/" className={styles.back} aria-label="Zurück zur Liste">
          ‹
        </Link>
        <h1 id="form-title">Neues Rezept</h1>
      </header>

      {state.kind === 'loading' && <p>Formular wird geladen</p>}
      {state.kind === 'error' && (
        <p className={styles.error}>Formular konnte nicht geladen werden</p>
      )}
      {state.kind === 'ok' && <Fields options={state.options} onSaved={onSaved} />}
    </section>
  )
}

function Fields({ options, onSaved }: { options: RecipeOptions; onSaved: () => void }) {
  const navigate = useNavigate()
  // Die Felder gehören zu React. Jede Eingabe ändert values, und die Felder zeigen values an.
  const [values, setValues] = useState(START_VALUES)
  const [errors, setErrors] = useState<InputErrors>({})
  const [saving, setSaving] = useState(false)
  const [saveFailed, setSaveFailed] = useState(false)

  // Liefert für ein Feld den Namen, den Wert, die Meldung und die Änderungsfunktion.
  function field(name: keyof RecipeInput) {
    return {
      name,
      value: values[name],
      error: errors[name],
      onChange: (value: string) => setValues((old) => ({ ...old, [name]: value })),
    }
  }

  async function save(event: FormEvent) {
    // Ohne preventDefault würde der Browser die Seite neu laden.
    event.preventDefault()
    setSaving(true)
    setSaveFailed(false)
    try {
      const result = await createRecipe(values)
      if (result.kind === 'invalid') {
        setErrors(result.errors)
        setSaving(false)
        return
      }
      onSaved()
      // replace verhindert, dass der Zurück-Knopf des Browsers wieder in das Formular führt.
      navigate(`/rezepte/${result.id}`, { replace: true })
    } catch {
      setSaveFailed(true)
      setSaving(false)
    }
  }

  return (
    // noValidate schaltet die Prüfung des Browsers aus. Geprüft wird allein im Backend.
    <form className={styles.form} onSubmit={save} noValidate>
      <SelectField label="Film" choices={options.films} {...field('filmId')} />
      <SelectField label="Entwickler" choices={options.developers} {...field('developerId')} />
      <div className={styles.pair}>
        <TextField label="Verdünnung" placeholder="1+25" {...field('dilution')} />
        <TextField label="Grundzeit 20 °C in min" placeholder="7:00" {...field('time')} />
      </div>
      <div className={styles.pair}>
        <TextField label="Temperaturfaktor k" placeholder="freiwillig" {...field('temperatureFactor')} />
        <div className={styles.field}>
          <span>Quelle</span>
          <span className={styles.fixed}>eigenes Rezept</span>
        </div>
      </div>
      <SelectField label="Kippschema" choices={options.agitationSchemes} {...field('agitationSchemeId')} />
      <SelectField label="Fixierer" choices={options.fixers} {...field('fixerId')} />
      <div className={styles.pair}>
        <TextField label="Verdünnung Fixierer" placeholder="1+5" {...field('fixerDilution')} />
        <TextField label="Fixierzeit in min" placeholder="3:00" {...field('fixTime')} />
      </div>

      {/* role="alert" lässt Vorleseprogramme die Meldung sofort ansagen. */}
      {Object.keys(errors).length > 0 && (
        <p className={styles.error} role="alert">
          Bitte prüfe die markierten Felder
        </p>
      )}
      {saveFailed && (
        <p className={styles.error} role="alert">
          Rezept konnte nicht gespeichert werden
        </p>
      )}

      {/* Während des Speicherns ist der Knopf gesperrt, damit kein Rezept doppelt entsteht. */}
      <button type="submit" className={styles.save} disabled={saving}>
        Speichern
      </button>
      <Link to="/" className={styles.cancel}>
        Abbrechen
      </Link>
    </form>
  )
}

type FieldProps = {
  name: string
  label: string
  value: string
  error?: string
  onChange: (value: string) => void
}

// Beschriftung, Eingabe und Meldung eines Textfelds.
function TextField({ name, label, placeholder, value, error, onChange }: FieldProps & { placeholder: string }) {
  return (
    <div className={styles.field}>
      <label htmlFor={name}>{label}</label>
      <input
        id={name}
        type="text"
        placeholder={placeholder}
        value={value}
        // aria-invalid und aria-describedby verbinden das Feld mit seiner Meldung.
        aria-invalid={error !== undefined}
        aria-describedby={error ? `${name}-error` : undefined}
        onChange={(event) => onChange(event.target.value)}
      />
      {error && (
        <span id={`${name}-error`} className={styles.fieldError}>
          {error}
        </span>
      )}
    </div>
  )
}

// Wie TextField, nur mit einer Auswahlliste.
function SelectField({ name, label, choices, value, error, onChange }: FieldProps & { choices: Choice[] }) {
  return (
    <div className={styles.field}>
      <label htmlFor={name}>{label}</label>
      <select
        id={name}
        value={value}
        aria-invalid={error !== undefined}
        aria-describedby={error ? `${name}-error` : undefined}
        onChange={(event) => onChange(event.target.value)}
      >
        <option value="">Bitte wählen</option>
        {choices.map((choice) => (
          <option key={choice.id} value={choice.id}>
            {choice.label}
          </option>
        ))}
      </select>
      {error && (
        <span id={`${name}-error`} className={styles.fieldError}>
          {error}
        </span>
      )}
    </div>
  )
}

export default RecipeForm
