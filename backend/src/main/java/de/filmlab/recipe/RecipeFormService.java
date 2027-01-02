package de.filmlab.recipe;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.filmlab.reference.AgitationScheme;
import de.filmlab.reference.AgitationSchemeRepository;
import de.filmlab.reference.Chemical;
import de.filmlab.reference.ChemicalRepository;
import de.filmlab.reference.Dilution;
import de.filmlab.reference.DilutionRepository;
import de.filmlab.reference.Film;
import de.filmlab.reference.FilmRepository;

/**
 * Fachlogik zum Formular. Sie liefert die Auswahllisten und legt eigene Rezepte an (F-05).
 */
@Service
public class RecipeFormService {

	private static final String DEVELOPER = "Entwickler";

	private static final String FIXER = "Fixierer";

	private final RecipeRepository recipes;

	private final FilmRepository films;

	private final ChemicalRepository chemicals;

	private final DilutionRepository dilutions;

	private final AgitationSchemeRepository agitationSchemes;

	public RecipeFormService(RecipeRepository recipes, FilmRepository films, ChemicalRepository chemicals,
			DilutionRepository dilutions, AgitationSchemeRepository agitationSchemes) {
		this.recipes = recipes;
		this.films = films;
		this.chemicals = chemicals;
		this.dilutions = dilutions;
		this.agitationSchemes = agitationSchemes;
	}

	@Transactional(readOnly = true)
	public RecipeOptions options() {
		return new RecipeOptions(
				films.findAllByOrderByOwnStockDescManufacturerAscNameAsc()
						.stream()
						.map(film -> new RecipeOptions.Choice(film.getId(),
								film.getManufacturer() + " " + film.getName()))
						.toList(),
				chemicalChoices(DEVELOPER),
				agitationSchemes.findAllByOrderByIdAsc()
						.stream()
						.map(scheme -> new RecipeOptions.Choice(scheme.getId(), scheme.getShortText()))
						.toList(),
				chemicalChoices(FIXER));
	}

	private List<RecipeOptions.Choice> chemicalChoices(String kind) {
		return chemicals.findByKindOrderByOwnStockDescManufacturerAscShortNameAsc(kind)
				.stream()
				.map(chemical -> new RecipeOptions.Choice(chemical.getId(),
						chemical.getManufacturer() + " " + chemical.getShortName()))
				.toList();
	}

	// Prüft die Eingaben, legt das Rezept an und gibt seine Nummer zurück.
	// Transactional fasst alle Schreibzugriffe zusammen. Schlägt einer fehl, wird nichts gespeichert,
	// auch keine neu angelegte Verdünnung.
	@Transactional
	public Long create(RecipeInput input) {
		Map<String, String> errors = RecipeInputCheck.check(input);

		// Die gewählten Einträge müssen in der Datenbank stehen. putIfAbsent ersetzt keine frühere Meldung.
		Film film = errors.containsKey("filmId") ? null : films.findById(input.filmId()).orElse(null);
		if (film == null) {
			errors.putIfAbsent("filmId", "Diesen Film gibt es nicht.");
		}
		Chemical developer = chemicalOfKind(input.developerId(), DEVELOPER);
		if (developer == null) {
			errors.putIfAbsent("developerId", "Diesen Entwickler gibt es nicht.");
		}
		Chemical fixer = chemicalOfKind(input.fixerId(), FIXER);
		if (fixer == null) {
			errors.putIfAbsent("fixerId", "Diesen Fixierer gibt es nicht.");
		}
		AgitationScheme agitationScheme = errors.containsKey("agitationSchemeId") ? null
				: agitationSchemes.findById(input.agitationSchemeId()).orElse(null);
		if (agitationScheme == null) {
			errors.putIfAbsent("agitationSchemeId", "Dieses Kippschema gibt es nicht.");
		}
		if (!errors.isEmpty()) {
			throw new InvalidRecipeException(errors);
		}

		// Ab hier sind alle Eingaben geprüft, deshalb liefern die Umwandlungen sicher einen Wert.
		BigDecimal time = RecipeInputCheck.parseMinutes(input.time()).orElseThrow();
		BigDecimal factor = RecipeInputCheck.parseFactor(input.temperatureFactor()).orElse(null);
		BigDecimal fixTime = RecipeInputCheck.parseMinutes(input.fixTime()).orElseThrow();
		Dilution dilution = dilution(developer, RecipeInputCheck.parseRatio(input.dilution()).orElseThrow());
		Dilution fixerDilution = dilution(fixer, RecipeInputCheck.parseRatio(input.fixerDilution()).orElseThrow());

		Recipe recipe = Recipe.own(film, dilution, agitationScheme, time, factor, fixerDilution, fixTime);
		return recipes.save(recipe).getId();
	}

	// Liefert die Chemikalie nur, wenn sie von der gesuchten Art ist. Sonst null.
	private Chemical chemicalOfKind(String id, String kind) {
		if (id == null) {
			return null;
		}
		return chemicals.findById(id)
				.filter(chemical -> kind.equals(chemical.getKind()))
				.orElse(null);
	}

	// Nimmt eine vorhandene Verdünnung mit diesem Verhältnis oder legt sie neu an.
	private Dilution dilution(Chemical chemical, RecipeInputCheck.Ratio ratio) {
		return dilutions
				.findFirstByChemicalIdAndPartsConcentrateAndPartsWater(chemical.getId(),
						BigDecimal.valueOf(ratio.concentrate()), BigDecimal.valueOf(ratio.water()))
				.orElseGet(() -> dilutions.save(Dilution.own(chemical, ratio.concentrate(), ratio.water())));
	}

}
