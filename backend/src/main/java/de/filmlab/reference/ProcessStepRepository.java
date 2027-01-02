package de.filmlab.reference;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Zugriff auf die Tabelle process_step. Spring erzeugt die fertige Klasse dazu.
 */
public interface ProcessStepRepository extends JpaRepository<ProcessStep, String> {
}
