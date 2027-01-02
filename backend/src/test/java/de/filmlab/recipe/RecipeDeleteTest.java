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
import org.springframework.transaction.annotation.Transactional;

/**
 * Integrationstest zum Löschen eines Rezepts (F-08).
 * Transactional macht nach jedem Test alle Änderungen rückgängig.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RecipeDeleteTest {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private RecipeRepository recipes;

	private Long idOf(String code) {
		return jdbcTemplate.queryForObject("select id from recipe where code = ?", Long.class, code);
	}

	private int countRecipes(Long id) {
		return jdbcTemplate.queryForObject("select count(*) from recipe where id = ?", Integer.class, id);
	}

	@Test
	void ownRecipeIsDeleted() {
		Long id = idOf("R-TRIX400-ADONAL-1+25-EIGEN");

		assertThat(mvc.delete().uri("/api/recipes/{id}", id)).hasStatus(HttpStatus.NO_CONTENT);

		// flush schickt das Löschen an die Datenbank, damit die Zählung es sieht.
		recipes.flush();
		assertThat(countRecipes(id)).isZero();
		assertThat(mvc.get().uri("/api/recipes/{id}", id)).hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void manufacturerRecipeIsProtected() {
		Long id = idOf("R-TRIX400-ADONAL-1+25");

		assertThat(mvc.delete().uri("/api/recipes/{id}", id)).hasStatus(HttpStatus.FORBIDDEN);

		recipes.flush();
		assertThat(countRecipes(id)).isEqualTo(1);
	}

	@Test
	void unknownRecipeIsNotFound() {
		assertThat(mvc.delete().uri("/api/recipes/{id}", 999999)).hasStatus(HttpStatus.NOT_FOUND);
	}

}
