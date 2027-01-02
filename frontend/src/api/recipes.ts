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
