package de.filmlab.recipe;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Schnittstelle für Entwicklungsrezepte.
 * GET /api/recipes liefert alle Rezepte für die Liste.
 */
// RestController heißt, die Klasse beantwortet Web-Anfragen und liefert die Rückgabe als JSON.
// RequestMapping legt den gemeinsamen Anfang aller Adressen dieser Klasse fest.
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

	private final RecipeRepository repository;

	// Spring übergibt das Repository beim Start selbst. Das nennt man Konstruktor-Injektion.
	public RecipeController(RecipeRepository repository) {
		this.repository = repository;
	}

	// Beantwortet GET /api/recipes. Die Reihenfolge legt das Repository fest.
	@GetMapping
	public List<RecipeSummary> list() {
		return repository.findAllForList()
				.stream()
				.map(RecipeSummary::from)
				.toList();
	}

	// Ein Eintrag der Liste. Die Entity geben wir nicht direkt heraus, damit die Schnittstelle
	// von der Datenbank unabhängig bleibt. origin ist "own" oder "manufacturer".
	public record RecipeSummary(Long id, String film, String developer, Integer ei, int pushStops,
			int temperatureC, Integer timeSeconds, String origin) {

		// Die Zeit eines Rezepts gilt immer für 20 °C.
		private static final int BASE_TEMPERATURE_C = 20;

		static RecipeSummary from(Recipe recipe) {
			return new RecipeSummary(
					recipe.getId(),
					recipe.getFilm().getManufacturer() + " " + recipe.getFilm().getName(),
					recipe.getDilution().getDisplayName(),
					recipe.getEi(),
					recipe.getPushStops(),
					BASE_TEMPERATURE_C,
					recipe.getTimeSeconds(),
					recipe.isOwn() ? "own" : "manufacturer");
		}

	}

}
