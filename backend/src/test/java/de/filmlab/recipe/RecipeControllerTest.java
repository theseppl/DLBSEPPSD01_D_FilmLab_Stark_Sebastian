package de.filmlab.recipe;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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

}
