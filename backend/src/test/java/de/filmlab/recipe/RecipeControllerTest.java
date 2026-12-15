package de.filmlab.recipe;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integrationstest der Rezept-Schnittstelle.
 * Anders als beim Health-Test läuft hier die ganze Anwendung mit Controller, Repository und der echten Datenbank filmlab_test.
 * Jeder Test wird am Ende zurückgerollt, damit keine Testdaten zurückbleiben.
 */
// AutoConfigureMockMvc richtet das Werkzeug für simulierte Web-Anfragen auch in einem SpringBootTest ein.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RecipeControllerTest {

	private static final String NAME = "Tri-X in Rodinal 1+50";

	// Werkzeug, das Web-Anfragen im Speicher simuliert.
	@Autowired
	private MockMvcTester mvc;

	// Schickt ein JSON mit dem gegebenen Namen per POST an die Schnittstelle.
	private MvcTestResult postRecipe(String name) {
		return mvc.post().uri("/api/recipes")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"" + name + "\"}")
				.exchange();
	}

	// Ein neues Rezept wird mit Status 201 beantwortet und enthält Name, id und Zeitpunkt der Anlage.
	@Test
	void createdRecipeIsReturnedWithIdAndCreationTime() {
		MvcTestResult result = postRecipe(NAME);

		assertThat(result).hasStatus(HttpStatus.CREATED);
		assertThat(result).bodyJson().extractingPath("$.name").isEqualTo(NAME);
		assertThat(result).bodyJson().extractingPath("$.id").isNotNull();
		assertThat(result).bodyJson().extractingPath("$.createdAt").isNotNull();
	}

	// Ein angelegtes Rezept steht danach in der Liste ganz oben. Es wurde also wirklich gespeichert.
	@Test
	void createdRecipeAppearsFirstInList() {
		postRecipe(NAME);

		assertThat(mvc.get().uri("/api/recipes"))
				.hasStatusOk()
				.bodyJson()
				.extractingPath("$[0].name")
				.isEqualTo(NAME);
	}

	// Ein Name nur aus Leerzeichen wird abgelehnt.
	@Test
	void blankNameIsRejected() {
		assertThat(postRecipe("   ")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	// Ein Name mit mehr als 200 Zeichen wird abgelehnt.
	@Test
	void tooLongNameIsRejected() {
		assertThat(postRecipe("a".repeat(201))).hasStatus(HttpStatus.BAD_REQUEST);
	}

}
