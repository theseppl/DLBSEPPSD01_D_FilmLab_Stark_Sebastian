package de.filmlab.recipe;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * Prüft, was der Service für die Detailansicht zusammenstellt. Die Tests nutzen die Datenbank filmlab_test.
 */
@SpringBootTest
@ActiveProfiles("test")
class RecipeServiceTest {

	@Autowired
	private RecipeService service;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	// Lädt die Detailansicht eines Rezepts über sein Kürzel aus der Fachdatenmappe.
	private RecipeDetail detailOf(String code) {
		Long id = jdbcTemplate.queryForObject("select id from recipe where code = ?", Long.class, code);
		return service.findDetail(id).orElseThrow();
	}

	// Das eigene Rezept zeigt die Werte aus dem Wireframe.
	@Test
	void ownRecipeShowsTheValuesOfTheWireframe() {
		RecipeDetail detail = detailOf("R-TRIX400-ADONAL-1+25-EIGEN");

		assertThat(detail.title()).isEqualTo("TRI-X 400 / Adonal 1+25");
		assertThat(detail.agitation()).isEqualTo("30 s ständig, dann alle 60 s dreimal kippen und aufklopfen");
		assertThat(detail.fixer()).isEqualTo(new RecipeDetail.Fixer("Adofix Plus 1+5", 180, 180));
		assertThat(detail.temperatureFactor()).isEqualByComparingTo("1.8");
		assertThat(detail.temperatureFactorAssumed()).isTrue();
	}

	@Test
	void recipeWithoutOwnFixerUsesTheStandardFixer() {
		RecipeDetail detail = detailOf("R-TRIX400-ADONAL-1+25");

		assertThat(detail.fixer()).isEqualTo(new RecipeDetail.Fixer("Adofix Plus 1+5", 180, 300));
	}

	@Test
	void pushRecipeNamesTheExposureIndex() {
		RecipeDetail detail = detailOf("R-TRIX400-KODAK-D76-EI1600");

		assertThat(detail.pushStops()).isEqualTo(2);
		assertThat(detail.ei()).isEqualTo(1600);
		assertThat(detail.iso()).isEqualTo(400);
	}

	@Test
	void missingValuesStayEmpty() {
		RecipeDetail detail = detailOf("R-TRIX400-KODAK-TMAX-EI3200");

		assertThat(detail.timeSeconds()).isNull();
		assertThat(detail.temperatureFactor()).isNull();
		assertThat(detail.temperatureFactorAssumed()).isFalse();
	}

	// Jedes Rezept der Datenbank lässt sich vollständig anzeigen.
	@Test
	void everyRecipeHasAgitationAndFixer() {
		List<Long> ids = jdbcTemplate.queryForList("select id from recipe", Long.class);

		for (Long id : ids) {
			RecipeDetail detail = service.findDetail(id).orElseThrow();

			assertThat(detail.agitation()).isNotBlank();
			assertThat(detail.fixer().name()).isNotBlank();
		}
	}

	@Test
	void unknownIdGivesNoRecipe() {
		assertThat(service.findDetail(999999L)).isEmpty();
	}

}
