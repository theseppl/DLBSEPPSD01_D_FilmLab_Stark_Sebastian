package de.filmlab.recipe;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Zugriff auf die Tabelle recipe.
 * Wir schreiben nur dieses Interface. Spring erzeugt beim Start die fertige Klasse dazu.
 * Sie bietet unter anderem save, findAll, findById, count und deleteById.
 */
// Die Typangaben nennen die Entity (Recipe) und den Typ ihres Schlüssels (Long).
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

	// Lädt alle Rezepte in der Reihenfolge der Liste. Eigene Rezepte stehen oben, das neueste zuerst.
	// Danach folgen Filme aus dem eigenen Bestand, der Rest ist nach Film, Push und Entwickler sortiert.
	// "join fetch" holt Film und Entwickler in derselben Abfrage. Ohne das wären sie nach der Abfrage
	// noch nicht geladen, und der spätere Zugriff im Controller schlüge fehl.
	@Query("""
			select r from Recipe r
			join fetch r.film f
			join fetch r.dilution d
			order by
				case when r.status = 'eigene Angabe' then 0 else 1 end,
				case when r.status = 'eigene Angabe' then r.id end desc,
				case when f.ownStock = true then 0 else 1 end,
				f.manufacturer, f.name, r.pushStops, d.displayName, r.id
			""")
	List<Recipe> findAllForList();

}
