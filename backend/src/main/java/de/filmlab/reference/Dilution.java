package de.filmlab.reference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

	// Viele Verdünnungen gehören zu einer Chemikalie (n zu 1).
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "chemical_id", nullable = false)
	private Chemical chemical;

	// Anzeigename, zum Beispiel "Adonal 1+25" oder "Adofix Plus 1+5".
	// Nur Verdünnungen von Entwicklern und Fixierern haben einen.
	@Column(name = "display_name", length = 60)
	private String displayName;

	// JPA braucht einen Konstruktor ohne Parameter.
	protected Dilution() {
	}

	public Chemical getChemical() {
		return chemical;
	}

	public String getDisplayName() {
		return displayName;
	}

}
