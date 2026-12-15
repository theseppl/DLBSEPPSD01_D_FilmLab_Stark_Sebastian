package de.filmlab.recipe;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Zugriff auf die Tabelle recipe.
 * Wir schreiben nur dieses Interface. Spring erzeugt beim Start die fertige Klasse dazu.
 * Sie bietet unter anderem save, findAll, findById, count und deleteById.
 */
// Die Typangaben nennen die Entity (Recipe) und den Typ ihres Schlüssels (Long).
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

}
