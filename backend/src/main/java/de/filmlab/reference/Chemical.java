package de.filmlab.reference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Eine Chemikalie aus den Stammdaten (Tabelle chemical).
 * Die Klasse bildet nur die Spalten ab, die die Anwendung zurzeit liest.
 */
@Entity
@Table(name = "chemical")
public class Chemical {

	@Id
	private String id;

	// Leitungswasser hat keinen Hersteller, deshalb darf das Feld leer sein.
	@Column(name = "manufacturer", length = 60)
	private String manufacturer;

	// JPA braucht einen Konstruktor ohne Parameter.
	protected Chemical() {
	}

	public String getManufacturer() {
		return manufacturer;
	}

}
