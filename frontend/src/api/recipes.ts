// Aufbau eines Rezepts, so wie das Backend es liefert. createdAt ist ein Zeitpunkt als Text (ISO 8601).
export type Recipe = {
  id: number
  name: string
  createdAt: string
}

// Holt alle Rezepte vom Server, das neueste steht zuerst. Bei einem Fehlerstatus wird ein Fehler geworfen.
export async function fetchRecipes(): Promise<Recipe[]> {
  const response = await fetch('/api/recipes')
  if (!response.ok) {
    throw new Error(`Backend antwortet mit Status ${response.status}`)
  }
  return response.json()
}

// Legt ein neues Rezept auf dem Server an und gibt das gespeicherte Rezept zurück.
export async function createRecipe(name: string): Promise<Recipe> {
  const response = await fetch('/api/recipes', {
    method: 'POST',
    // Die Kopfzeile sagt dem Server, dass der Inhalt der Anfrage JSON ist.
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ name }),
  })
  if (!response.ok) {
    throw new Error(`Backend antwortet mit Status ${response.status}`)
  }
  return response.json()
}
