package de.filmlab.health;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Testet den Health-Endpunkt.
 * WebMvcTest lädt nur die Web-Schicht und den genannten Controller.
 * Es startet weder ein echter Server noch eine Datenbank.
 */
@WebMvcTest(HealthController.class)
class HealthControllerTest {

	// Werkzeug, das Web-Anfragen im Speicher simuliert.
	@Autowired
	private MockMvcTester mvc;

	// Prüft, dass der Endpunkt antwortet und das Feld status den Wert ok hat.
	@Test
	void healthReportsStatusOk() {
		assertThat(mvc.get().uri("/api/health"))
				.hasStatusOk()
				.bodyJson()
				.extractingPath("$.status")
				.isEqualTo("ok");
	}

	// Prüft, dass das Feld service den Namen des Dienstes enthält.
	@Test
	void healthNamesTheService() {
		assertThat(mvc.get().uri("/api/health"))
				.hasStatusOk()
				.bodyJson()
				.extractingPath("$.service")
				.isEqualTo("filmlab-backend");
	}

}
