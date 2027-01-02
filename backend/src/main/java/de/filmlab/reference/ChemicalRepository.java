package de.filmlab.reference;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChemicalRepository extends JpaRepository<Chemical, String> {

	// Alle Chemikalien einer Art, der eigene Bestand zuerst.
	List<Chemical> findByKindOrderByOwnStockDescManufacturerAscShortNameAsc(String kind);

}
