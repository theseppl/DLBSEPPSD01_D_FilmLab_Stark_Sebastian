package de.filmlab.recipe;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.filmlab.reference.Dilution;
import de.filmlab.reference.Film;
import de.filmlab.reference.ProcessStep;
import de.filmlab.reference.ProcessStepRepository;

/**
 * Fachlogik zu den Rezepten. Sie liegt zwischen Controller und Repository.
 * Der Service stellt aus den Tabellen zusammen, was die Detailansicht anzeigt, und löscht eigene Rezepte (F-08).
 */
@Service
public class RecipeService {

	// Fixierschritt des eigenen Standardablaufs. Er gilt, wenn ein Rezept keinen eigenen Fixierer hat.
	private static final String STANDARD_FIXING_STEP = "PS-ADOX-3";

	// Die Grundzeit eines Rezepts gilt immer für 20 °C.
	private static final int BASE_TEMPERATURE_C = 20;

	// Mögliche Ergebnisse beim Löschen. PROTECTED heißt, das Rezept stammt vom Hersteller.
	public enum DeleteResult {
		DELETED, NOT_FOUND, PROTECTED
	}

	private final RecipeRepository recipes;

	private final ProcessStepRepository processSteps;

	public RecipeService(RecipeRepository recipes, ProcessStepRepository processSteps) {
		this.recipes = recipes;
		this.processSteps = processSteps;
	}

	// Liefert ein Rezept oder nichts, wenn es die Nummer nicht gibt.
	// Transactional hält die Verbindung zur Datenbank während der Methode offen. Dadurch kann JPA
	// Film, Entwickler und die anderen verknüpften Zeilen nachladen, sobald wir auf sie zugreifen.
	@Transactional(readOnly = true)
	public Optional<RecipeDetail> findDetail(Long id) {
		return recipes.findById(id).map(this::toDetail);
	}

	// Löscht ein eigenes Rezept. Herstellerrezepte bleiben erhalten.
	// Zeitpunkte des Rezepts entfernt die Datenbank mit (ON DELETE CASCADE aus V4).
	@Transactional
	public DeleteResult delete(Long id) {
		Optional<Recipe> found = recipes.findById(id);
		if (found.isEmpty()) {
			return DeleteResult.NOT_FOUND;
		}
		if (!found.get().isOwn()) {
			return DeleteResult.PROTECTED;
		}
		recipes.delete(found.get());
		return DeleteResult.DELETED;
	}

	private RecipeDetail toDetail(Recipe recipe) {
		Film film = recipe.getFilm();
		Dilution dilution = recipe.getDilution();

		return new RecipeDetail(
				recipe.getId(),
				recipe.isOwn() ? "own" : "manufacturer",
				film.getName() + " / " + dilution.getDisplayName(),
				film.getManufacturer() + " " + film.getName(),
				film.getIso(),
				dilution.getChemical().getManufacturer() + " " + dilution.getDisplayName(),
				recipe.getPushStops(),
				recipe.getEi(),
				BASE_TEMPERATURE_C,
				recipe.getTimeSeconds(),
				recipe.getTemperatureFactor(),
				recipe.isTemperatureFactorAssumed(),
				recipe.getAgitationScheme().getShortText(),
				fixer(recipe));
	}

	// Fixierer des Rezepts. Steht keiner am Rezept, kommt er aus dem eigenen Standardablauf.
	private RecipeDetail.Fixer fixer(Recipe recipe) {
		if (recipe.getFixerDilution() != null) {
			Integer seconds = Recipe.toSeconds(recipe.getFixMinutes());
			return new RecipeDetail.Fixer(recipe.getFixerDilution().getDisplayName(), seconds, seconds);
		}
		ProcessStep step = processSteps.findById(STANDARD_FIXING_STEP).orElseThrow();
		return new RecipeDetail.Fixer(step.getDilution().getDisplayName(),
				Recipe.toSeconds(step.getMinutesFrom()), Recipe.toSeconds(step.getMinutesTo()));
	}

}
