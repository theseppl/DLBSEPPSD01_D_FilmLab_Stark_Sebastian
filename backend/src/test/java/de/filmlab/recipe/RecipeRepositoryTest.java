package de.filmlab.recipe;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Prüft das Laden der Rezepte aus der echten Testdatenbank filmlab_test.
 * Die Klasse hat absichtlich kein Transactional. Lädt die Abfrage Film und Entwickler nicht mit,
 * schlägt der spätere Zugriff darauf fehl und der Test zeigt den Fehler.
 */
@SpringBootTest
@ActiveProfiles("test")
class RecipeRepositoryTest {

	@Autowired
	private RecipeRepository repository;

	@Test
	void allRecipesAreLoadedWithFilmAndDeveloper() {
		List<Recipe> recipes = repository.findAllForList();

		assertThat(recipes).hasSize(64);
		assertThat(recipes).allSatisfy(recipe -> {
			assertThat(recipe.getFilm().getName()).isNotBlank();
			assertThat(recipe.getDilution().getDisplayName()).isNotBlank();
		});
	}

	// Das eigene Rezept steht oben. Seine 7,00 Minuten ergeben 420 Sekunden.
	@Test
	void ownRecipeComesFirst() {
		Recipe first = repository.findAllForList().get(0);

		assertThat(first.getCode()).isEqualTo("R-TRIX400-ADONAL-1+25-EIGEN");
		assertThat(first.isOwn()).isTrue();
		assertThat(first.getTimeSeconds()).isEqualTo(420);
	}

	// Für dieses Push-Rezept nennt der Hersteller keine Zeit bei 20 °C.
	@Test
	void recipeWithoutTimeAt20CelsiusHasNoSeconds() {
		Recipe recipe = repository.findAllForList().stream()
				.filter(candidate -> "R-TRIX400-KODAK-TMAX-EI3200".equals(candidate.getCode()))
				.findFirst()
				.orElseThrow();

		assertThat(recipe.getTimeSeconds()).isNull();
	}

}
