package de.filmlab.reference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Eine Verdünnung einer Chemikalie aus den Stammdaten (Tabelle dilution).
 * Die Klasse bildet nur die Spalten ab, die die Anwendung zurzeit liest.
 */
@Entity
@Table(name = "dilution")
public class Dilution {

	// Kürzel als Schlüssel, zum Beispiel V-ADONAL-1+25.
	@Id
	private String id;

	// Anzeigename in der Rezeptliste, zum Beispiel "Adonal 1+25". Nur Verdünnungen von Entwicklern haben einen.
	@Column(name = "display_name", length = 60)
	private String displayName;

	// JPA braucht einen Konstruktor ohne Parameter.
	protected Dilution() {
	}

	public String getDisplayName() {
		return displayName;
	}

}
