package de.filmlab.database;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * Prüft, dass Flyway die Migrationen gegen eine echte PostgreSQL-Datenbank ausgeführt hat.
 * Das Profil test sorgt dafür, dass die Testdatenbank filmlab_test genutzt wird.
 */
@SpringBootTest
@ActiveProfiles("test")
class FlywayMigrationTest {

	// JdbcTemplate schickt SQL-Abfragen direkt an die Datenbank.
	@Autowired
	private JdbcTemplate jdbcTemplate;

	// Flyway trägt jede erfolgreich ausgeführte Migration in die Tabelle flyway_schema_history ein.
	@Test
	void migrationV1IsApplied() {
		Integer count = jdbcTemplate.queryForObject(
				"select count(*) from flyway_schema_history where version = '1' and success", Integer.class);

		assertThat(count).isEqualTo(1);
	}

	// Die erste Migration legt die Tabelle recipe an.
	@Test
	void recipeTableExists() {
		Integer count = jdbcTemplate.queryForObject(
				"select count(*) from information_schema.tables"
						+ " where table_schema = current_schema() and table_name = 'recipe'",
				Integer.class);

		assertThat(count).isEqualTo(1);
	}

}
