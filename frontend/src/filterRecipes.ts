import type { RecipeSummary } from './api/recipes'

// Auswahl nach Herkunft. "all" zeigt alle Rezepte.
export type OriginFilter = 'all' | RecipeSummary['origin']

// Vereinfacht Text für den Vergleich. Groß- und Kleinschreibung und Bindestriche zählen nicht,
// damit "trix" den Film "TRI-X" findet und "d76" den Entwickler "D-76".
function normalize(text: string): string {
  return text.toLowerCase().replaceAll('-', '')
}

// Gibt die Rezepte zurück, die zu Suchtext und Herkunft passen. Die Reihenfolge bleibt erhalten.
// Bei mehreren Wörtern muss jedes im Film oder im Entwickler vorkommen.
export function filterRecipes(
  recipes: RecipeSummary[],
  search: string,
  origin: OriginFilter,
): RecipeSummary[] {
  const words = normalize(search).split(' ').filter((word) => word !== '')
  return recipes.filter((recipe) => {
    const text = normalize(`${recipe.film} ${recipe.developer}`)
    return (
      (origin === 'all' || recipe.origin === origin) &&
      words.every((word) => text.includes(word))
    )
  })
}
