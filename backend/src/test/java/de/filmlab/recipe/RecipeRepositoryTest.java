package de.filmlab.recipe;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * Prüft Speichern und Laden von Rezepten gegen die echte Testdatenbank filmlab_test.
 * Jeder Test läuft in einer Transaktion, die am Ende zurückgerollt wird. So bleiben keine Testdaten zurück.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RecipeRepositoryTest {

	@Autowired
	private RecipeRepository repository;

	// Der EntityManager ist der Zwischenspeicher von JPA. Wir leeren ihn im Test, damit wirklich aus der Datenbank gelesen wird.
	@PersistenceContext
	private EntityManager entityManager;

	// Speichert ein Rezept, liest es neu aus der Datenbank und prüft seine Werte.
	@Test
	void savedRecipeCanBeLoadedAgain() {
		Recipe saved = repository.save(new Recipe("Tri-X in Rodinal 1+50"));
		entityManager.flush();
		entityManager.clear();

		Recipe loaded = repository.findById(saved.getId()).orElseThrow();

		assertThat(saved.getId()).isNotNull();
		assertThat(loaded.getName()).isEqualTo("Tri-X in Rodinal 1+50");
		assertThat(loaded.getCreatedAt()).isNotNull();
	}

	// Jedes gespeicherte Rezept erhöht die Anzahl der Zeilen um eins.
	@Test
	void everySavedRecipeIsCounted() {
		long before = repository.count();

		repository.save(new Recipe("HP5 in ID-11"));
		repository.save(new Recipe("Delta 100 in DD-X"));

		assertThat(repository.count()).isEqualTo(before + 2);
	}

}
