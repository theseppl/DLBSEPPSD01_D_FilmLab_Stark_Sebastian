package de.filmlab.recipe;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/**
 * Integrationstest der Rezept-Schnittstelle.
 * Anders als beim Health-Test läuft hier die ganze Anwendung mit Controller, Repository und der echten Datenbank filmlab_test.
 */
// AutoConfigureMockMvc richtet das Werkzeug für simulierte Web-Anfragen auch in einem SpringBootTest ein.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RecipeControllerTest {

	// Werkzeug, das Web-Anfragen im Speicher simuliert.
	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void listContainsAllRecipes() {
		assertThat(mvc.get().uri("/api/recipes"))
				.hasStatusOk()
				.bodyJson()
				.extractingPath("$")
				.asArray()
				.hasSize(64);
	}

	// Ein Eintrag enthält alle Werte, die die Liste anzeigt.
	@Test
	void entryContainsTheValuesOfTheList() {
		MvcTestResult result = mvc.get().uri("/api/recipes").exchange();

		assertThat(result).bodyJson().extractingPath("$[0].film").isEqualTo("Kodak TRI-X 400");
		assertThat(result).bodyJson().extractingPath("$[0].developer").isEqualTo("Adonal 1+25");
		assertThat(result).bodyJson().extractingPath("$[0].temperatureC").isEqualTo(20);
		assertThat(result).bodyJson().extractingPath("$[0].timeSeconds").isEqualTo(420);
		assertThat(result).bodyJson().extractingPath("$[0].origin").isEqualTo("own");
	}

	@Test
	void manufacturerRecipeIsMarked() {
		assertThat(mvc.get().uri("/api/recipes"))
				.bodyJson()
				.extractingPath("$[1].origin")
				.isEqualTo("manufacturer");
	}

	// Die Detailansicht liefert die Werte als JSON.
	@Test
	void detailContainsTheValuesOfOneRecipe() {
		Long id = jdbcTemplate.queryForObject(
				"select id from recipe where code = 'R-TRIX400-ADONAL-1+25-EIGEN'", Long.class);

		MvcTestResult result = mvc.get().uri("/api/recipes/{id}", id).exchange();

		assertThat(result).hasStatusOk();
		assertThat(result).bodyJson().extractingPath("$.title").isEqualTo("TRI-X 400 / Adonal 1+25");
		assertThat(result).bodyJson().extractingPath("$.film").isEqualTo("Kodak TRI-X 400");
		assertThat(result).bodyJson().extractingPath("$.developer").isEqualTo("ADOX Adonal 1+25");
		assertThat(result).bodyJson().extractingPath("$.timeSeconds").isEqualTo(420);
		assertThat(result).bodyJson().extractingPath("$.fixer.name").isEqualTo("Adofix Plus 1+5");
	}

	@Test
	void unknownRecipeIsNotFound() {
		assertThat(mvc.get().uri("/api/recipes/{id}", 999999)).hasStatus(HttpStatus.NOT_FOUND);
	}

}
