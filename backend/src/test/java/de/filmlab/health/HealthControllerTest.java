package de.filmlab.health;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(HealthController.class)
class HealthControllerTest {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void healthReportsStatusOk() {
		assertThat(mvc.get().uri("/api/health"))
				.hasStatusOk()
				.bodyJson()
				.extractingPath("$.status")
				.isEqualTo("ok");
	}

	@Test
	void healthNamesTheService() {
		assertThat(mvc.get().uri("/api/health"))
				.hasStatusOk()
				.bodyJson()
				.extractingPath("$.service")
				.isEqualTo("filmlab-backend");
	}

}
