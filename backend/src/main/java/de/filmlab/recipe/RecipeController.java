package de.filmlab.recipe;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Schnittstelle für Entwicklungsrezepte.
 * GET /api/recipes liefert alle Rezepte für die Liste.
 * GET /api/recipes/{id} liefert ein Rezept mit allen Werten für die Detailansicht.
 * GET /api/recipes/options liefert die Auswahllisten des Formulars.
 * POST /api/recipes legt ein eigenes Rezept an.
 * DELETE /api/recipes/{id} löscht ein eigenes Rezept.
 */
// RestController heißt, die Klasse beantwortet Web-Anfragen und liefert die Rückgabe als JSON.
// RequestMapping legt den gemeinsamen Anfang aller Adressen dieser Klasse fest.
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

	private final RecipeRepository repository;

	private final RecipeService service;

	private final RecipeFormService formService;

	// Spring übergibt Repository und Services beim Start selbst. Das nennt man Konstruktor-Injektion.
	public RecipeController(RecipeRepository repository, RecipeService service, RecipeFormService formService) {
		this.repository = repository;
		this.service = service;
		this.formService = formService;
	}

	// Beantwortet GET /api/recipes. Die Reihenfolge legt das Repository fest.
	@GetMapping
	public List<RecipeSummary> list() {
		return repository.findAllForList()
				.stream()
				.map(RecipeSummary::from)
				.toList();
	}

	@GetMapping("/options")
	public RecipeOptions options() {
		return formService.options();
	}

	// RequestBody liest das JSON der Anfrage in ein RecipeInput.
	// Bei Erfolg antwortet das Backend mit 201 (angelegt) und nennt die Nummer und die Adresse des Rezepts.
	@PostMapping
	public ResponseEntity<CreatedRecipe> create(@RequestBody RecipeInput input) {
		Long id = formService.create(input);
		return ResponseEntity.created(URI.create("/api/recipes/" + id)).body(new CreatedRecipe(id));
	}

	// Fängt fehlerhafte Eingaben ab und antwortet mit 400 und den Meldungen je Feld.
	@ExceptionHandler(InvalidRecipeException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public InputErrors invalidInput(InvalidRecipeException exception) {
		return new InputErrors(exception.getErrors());
	}

	// Beantwortet zum Beispiel GET /api/recipes/5. Gibt es die Nummer nicht, antwortet das Backend mit 404.
	@GetMapping("/{id}")
	public RecipeDetail detail(@PathVariable Long id) {
		return service.findDetail(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	// Antwortet mit 204 (gelöscht), 404 (gibt es nicht) oder 403 (Herstellerrezept, nicht erlaubt).
	// Der switch muss alle Ergebnisse behandeln, sonst übersetzt Java die Klasse nicht.
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		return switch (service.delete(id)) {
			case DELETED -> ResponseEntity.noContent().build();
			case NOT_FOUND -> ResponseEntity.notFound().build();
			case PROTECTED -> ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		};
	}

	public record CreatedRecipe(Long id) {
	}

	public record InputErrors(Map<String, String> errors) {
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
