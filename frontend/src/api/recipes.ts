// Ein Eintrag der Rezeptliste, so wie das Backend ihn liefert.
export type RecipeSummary = {
  id: number
  film: string
  developer: string
  // Belichtungsindex. Manche Quellen nennen keinen.
  ei: number | null
  // Um wie viele Blenden gepusht wird. 0 bedeutet normale Entwicklung.
  pushStops: number
  temperatureC: number
  // Entwicklungszeit in Sekunden. Leer, wenn die Quelle bei dieser Temperatur keine Zeit nennt.
  timeSeconds: number | null
  origin: 'own' | 'manufacturer'
}

// Holt alle Rezepte vom Server in der Reihenfolge der Liste. Bei einem Fehlerstatus wird ein Fehler geworfen.
export async function fetchRecipes(): Promise<RecipeSummary[]> {
  const response = await fetch('/api/recipes')
  if (!response.ok) {
    throw new Error(`Backend antwortet mit Status ${response.status}`)
  }
  return response.json()
}

// Ein Rezept mit den Werten der Detailansicht. null heißt, es gibt keine Angabe.
export type RecipeDetail = {
  id: number
  origin: 'own' | 'manufacturer'
  // Überschrift ohne Herstellernamen, zum Beispiel "TRI-X 400 / Adonal 1+25".
  title: string
  film: string
  iso: number | null
  developer: string
  // Um wie viele Blenden gepusht wird. 0 bedeutet normale Entwicklung.
  pushStops: number
  // Wert, mit dem belichtet wurde. Angezeigt wird er nur bei Push-Rezepten.
  ei: number | null
  temperatureC: number
  timeSeconds: number | null
  temperatureFactor: number | null
  // Wahr, wenn der Faktor k nur geschätzt ist.
  temperatureFactorAssumed: boolean
  agitation: string
  fixer: {
    name: string
    secondsFrom: number | null
    secondsTo: number | null
  }
}

// Holt ein Rezept. Gibt es die Nummer nicht, ist das Ergebnis null. Bei anderen Fehlern wird ein Fehler geworfen.
export async function fetchRecipe(id: string): Promise<RecipeDetail | null> {
  const response = await fetch(`/api/recipes/${encodeURIComponent(id)}`)
  if (response.status === 404) {
    return null
  }
  if (!response.ok) {
    throw new Error(`Backend antwortet mit Status ${response.status}`)
  }
  return response.json()
}

// Ein Eintrag einer Auswahlliste. id geht an das Backend, label ist der sichtbare Text.
export type Choice = {
  id: string
  label: string
}

export type RecipeOptions = {
  films: Choice[]
  developers: Choice[]
  agitationSchemes: Choice[]
  fixers: Choice[]
}

// Holt den Inhalt der Auswahllisten für das Formular.
export async function fetchRecipeOptions(): Promise<RecipeOptions> {
  const response = await fetch('/api/recipes/options')
  if (!response.ok) {
    throw new Error(`Backend antwortet mit Status ${response.status}`)
  }
  return response.json()
}

// Eingaben des Formulars. Alle Werte gehen als Text an das Backend, dort werden sie geprüft.
export type RecipeInput = {
  filmId: string
  developerId: string
  dilution: string
  time: string
  temperatureFactor: string
  agitationSchemeId: string
  fixerId: string
  fixerDilution: string
  fixTime: string
}

// Meldungen des Backends je Feld. Fehlt ein Feld, ist es in Ordnung.
export type InputErrors = Partial<Record<keyof RecipeInput, string>>

// Ergebnis des Speicherns. Entweder gibt es die Nummer des neuen Rezepts oder Meldungen zu den Eingaben.
export type SaveResult =
  | { kind: 'saved'; id: number }
  | { kind: 'invalid'; errors: InputErrors }

// Legt ein Rezept an. Status 400 heißt, Eingaben sind fehlerhaft. Bei anderen Fehlern wird ein Fehler geworfen.
export async function createRecipe(input: RecipeInput): Promise<SaveResult> {
  const response = await fetch('/api/recipes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(input),
  })
  if (response.status === 400) {
    const body: { errors?: InputErrors } = await response.json()
    if (body.errors) {
      return { kind: 'invalid', errors: body.errors }
    }
  }
  if (!response.ok) {
    throw new Error(`Backend antwortet mit Status ${response.status}`)
  }
  const body: { id: number } = await response.json()
  return { kind: 'saved', id: body.id }
}

// Löscht ein eigenes Rezept. 404 zählt als Erfolg, denn dann ist das Rezept schon weg.
export async function deleteRecipe(id: number): Promise<void> {
  const response = await fetch(`/api/recipes/${id}`, { method: 'DELETE' })
  if (!response.ok && response.status !== 404) {
    throw new Error(`Backend antwortet mit Status ${response.status}`)
  }
}
