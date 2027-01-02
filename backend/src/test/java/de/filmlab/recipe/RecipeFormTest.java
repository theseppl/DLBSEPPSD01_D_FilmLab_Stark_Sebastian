package de.filmlab.recipe;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integrationstest zum Anlegen eines Rezepts (F-05).
 * Transactional macht nach jedem Test alle Änderungen rückgängig. Die Testdatenbank bleibt dadurch gleich.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RecipeFormTest {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private RecipeFormService formService;

	@Autowired
	private RecipeService recipeService;

	@Autowired
	private RecipeRepository recipes;

	// Eingaben mit wählbarer Verdünnung und Zeit.
	private static RecipeInput input(String dilution, String time) {
		return new RecipeInput("F-TRIX400", "C-ADONAL", dilution, time, "", "K-EIGEN-30-60", "C-ADOFIX-PLUS",
				"1+5", "3:00");
	}

	private int count(String table) {
		return jdbcTemplate.queryForObject("select count(*) from " + table, Integer.class);
	}

	@Test
	void optionsListTheEntriesOfTheDataSheets() {
		RecipeOptions options = formService.options();

		assertThat(options.films()).hasSize(22);
		assertThat(options.developers()).hasSize(7);
		assertThat(options.fixers()).hasSize(2);
		assertThat(options.agitationSchemes()).hasSize(4);
		assertThat(options.developers()).contains(new RecipeOptions.Choice("C-ADONAL", "ADOX Adonal"));
		assertThat(options.developers()).allSatisfy(choice -> assertThat(choice.label()).doesNotContain("null"));
	}

	// Das neue Rezept ist ein eigenes Rezept und steht oben in der Liste.
	@Test
	void createdRecipeIsOwnAndComesFirst() {
		Long id = formService.create(input("1+25", "7:30"));

		RecipeDetail detail = recipeService.findDetail(id).orElseThrow();
		assertThat(detail.origin()).isEqualTo("own");
		assertThat(detail.title()).isEqualTo("TRI-X 400 / Adonal 1+25");
		assertThat(detail.timeSeconds()).isEqualTo(450);
		assertThat(detail.temperatureFactor()).isNull();
		assertThat(detail.fixer()).isEqualTo(new RecipeDetail.Fixer("Adofix Plus 1+5", 180, 180));
		assertThat(recipes.findAllForList().get(0).getId()).isEqualTo(id);
	}

	@Test
	void knownDilutionIsReused() {
		int before = count("dilution");

		formService.create(input("1+50", "14:00"));
		recipes.flush();

		assertThat(count("dilution")).isEqualTo(before);
	}

	@Test
	void unknownDilutionIsAdded() {
		int before = count("dilution");

		Long id = formService.create(input("1+100", "18:00"));
		recipes.flush();

		assertThat(count("dilution")).isEqualTo(before + 1);
		assertThat(recipeService.findDetail(id).orElseThrow().title()).isEqualTo("TRI-X 400 / Adonal 1+100");
	}

	@Test
	void postCreatesTheRecipe() {
		MvcTestResult result = mvc.post().uri("/api/recipes")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"filmId":"F-TRIX400","developerId":"C-ADONAL","dilution":"1+25","time":"7:00",
						"temperatureFactor":"1,8","agitationSchemeId":"K-EIGEN-30-60",
						"fixerId":"C-ADOFIX-PLUS","fixerDilution":"1+5","fixTime":"3:00"}
						""")
				.exchange();

		assertThat(result).hasStatus(HttpStatus.CREATED);
		assertThat(result).bodyJson().hasPath("$.id");
	}

	// Fehlerhafte Eingaben ergeben 400 mit einer Meldung je Feld, gespeichert wird nichts.
	@Test
	void postWithInvalidInputIsRejected() {
		int before = count("recipe");

		MvcTestResult result = mvc.post().uri("/api/recipes")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"filmId":"F-UNBEKANNT","developerId":"C-ADOFIX-PLUS","dilution":"1+25","time":"sieben",
						"agitationSchemeId":"K-EIGEN-30-60","fixerId":"C-ADOFIX-PLUS","fixerDilution":"1+5",
						"fixTime":"3:00"}
						""")
				.exchange();

		assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(result).bodyJson().hasPath("$.errors.filmId");
		// Ein Fixierer zählt nicht als Entwickler.
		assertThat(result).bodyJson().hasPath("$.errors.developerId");
		assertThat(result).bodyJson().hasPath("$.errors.time");
		assertThat(count("recipe")).isEqualTo(before);
	}

}
