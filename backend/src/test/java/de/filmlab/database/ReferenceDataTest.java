package de.filmlab.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Prüft, dass die Stammdaten der Fachdatenmappe in der Testdatenbank angekommen sind
 * und dass die Datenbank fehlerhafte Zeilen ablehnt.
 */
@SpringBootTest
@ActiveProfiles("test")
class ReferenceDataTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	// Der Test läuft einmal je Eintrag. Links steht die Tabelle, rechts die erwartete Anzahl an Zeilen.
	@ParameterizedTest
	@CsvSource({ "source, 8", "film, 22", "chemical, 14", "dilution, 14", "agitation_scheme, 4",
			"process_step, 12", "domain_rule, 16", "recipe, 64", "time_temperature, 122" })
	void tableContainsAllRows(String table, int expected) {
		Integer count = jdbcTemplate.queryForObject("select count(*) from " + table, Integer.class);

		assertThat(count).isEqualTo(expected);
	}

	// Stichprobe über zwei Tabellen. Die Verdünnung 1+50 gehört zum Entwickler Adonal.
	@Test
	void dilutionBelongsToItsChemical() {
		String name = jdbcTemplate.queryForObject(
				"select c.name from dilution d join chemical c on c.id = d.chemical_id where d.id = 'V-ADONAL-1+50'",
				String.class);

		assertThat(name).isEqualTo("Adonal (Rodinal-Rezeptur)");
	}

	// Stichprobe. Die Zeitpunkte hängen am richtigen Rezept, hier Tri-X in T-MAX mit fünf Temperaturen.
	@Test
	void timePointsBelongToTheirRecipe() {
		Integer count = jdbcTemplate.queryForObject(
				"select count(*) from time_temperature t join recipe r on r.id = t.recipe_id"
						+ " where r.code = 'R-TRIX400-KODAK-TMAX'",
				Integer.class);

		assertThat(count).isEqualTo(5);
	}

	// Ein Film mit unbekannter Quelle wird abgelehnt (Fremdschlüssel).
	// Transactional sorgt dafür, dass nichts zurückbleibt, falls die Datenbank die Zeile doch annimmt.
	@Test
	@Transactional
	void filmWithUnknownSourceIsRejected() {
		assertThatThrownBy(() -> insertFilm("Q99", "Annahme"))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	// Ein Film mit einem unbekannten Status wird abgelehnt (CHECK).
	@Test
	@Transactional
	void filmWithUnknownStatusIsRejected() {
		assertThatThrownBy(() -> insertFilm("Q01", "geraten"))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	// Legt einen Testfilm mit der gegebenen Quelle und dem gegebenen Status an.
	private void insertFilm(String sourceId, String status) {
		jdbcTemplate.update("insert into film (id, manufacturer, name, own_stock, source_id, status)"
				+ " values ('F-TEST', 'Test', 'Testfilm', false, ?, ?)", sourceId, status);
	}

}
