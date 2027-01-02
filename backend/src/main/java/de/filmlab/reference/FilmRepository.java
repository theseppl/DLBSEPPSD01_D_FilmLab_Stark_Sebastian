package de.filmlab.reference;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FilmRepository extends JpaRepository<Film, String> {

	// Spring leitet die Abfrage aus dem Methodennamen ab. Filme aus dem eigenen Bestand stehen oben.
	List<Film> findAllByOrderByOwnStockDescManufacturerAscNameAsc();

}
