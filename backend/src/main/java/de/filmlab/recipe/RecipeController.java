package de.filmlab.recipe;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Schnittstelle für Entwicklungsrezepte.
 * GET /api/recipes liefert alle Rezepte und POST /api/recipes legt ein neues an.
 */
// RestController heißt, die Klasse beantwortet Web-Anfragen und liefert die Rückgabe als JSON.
// RequestMapping legt den gemeinsamen Anfang aller Adressen dieser Klasse fest.
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

	// Höchstlänge des Namens, wie in der Tabelle recipe.
	private static final int MAX_NAME_LENGTH = 200;

	private final RecipeRepository repository;

	// Spring übergibt das Repository beim Start selbst. Das nennt man Konstruktor-Injektion.
	public RecipeController(RecipeRepository repository) {
		this.repository = repository;
	}

	// Beantwortet GET /api/recipes mit allen Rezepten, das neueste steht oben.
	@GetMapping
	public List<RecipeResponse> list() {
		return repository.findAll(Sort.by(Sort.Direction.DESC, "id"))
				.stream()
				.map(RecipeResponse::from)
				.toList();
	}

	// Beantwortet POST /api/recipes. Das neue Rezept kommt als JSON im Körper der Anfrage.
	// Bei Erfolg lautet der Status 201 (angelegt), bei einem ungültigen Namen 400 (fehlerhafte Anfrage).
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public RecipeResponse create(@RequestBody CreateRecipeRequest request) {
		String name = request.name() == null ? "" : request.name().trim();

		if (name.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Der Name darf nicht leer sein.");
		}
		if (name.length() > MAX_NAME_LENGTH) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Der Name darf höchstens " + MAX_NAME_LENGTH + " Zeichen haben.");
		}

		return RecipeResponse.from(repository.save(new Recipe(name)));
	}

	// Aufbau der Anfrage zum Anlegen. Spring macht aus {"name":"..."} ein solches Objekt.
	public record CreateRecipeRequest(String name) {
	}

	// Aufbau der Antwort. Die Entity geben wir nicht direkt heraus, damit die Schnittstelle von der Datenbank unabhängig bleibt.
	public record RecipeResponse(Long id, String name, Instant createdAt) {

		static RecipeResponse from(Recipe recipe) {
			return new RecipeResponse(recipe.getId(), recipe.getName(), recipe.getCreatedAt());
		}

	}

}
