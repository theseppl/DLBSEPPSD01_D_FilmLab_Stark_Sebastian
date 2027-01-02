package de.filmlab.reference;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DilutionRepository extends JpaRepository<Dilution, String> {

	// Sucht eine vorhandene Verdünnung mit demselben Verhältnis.
	Optional<Dilution> findFirstByChemicalIdAndPartsConcentrateAndPartsWater(String chemicalId,
			BigDecimal partsConcentrate, BigDecimal partsWater);

}
