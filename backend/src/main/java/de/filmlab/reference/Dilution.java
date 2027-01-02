package de.filmlab.reference;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Eine Verdünnung einer Chemikalie (Tabelle dilution).
 * Die meisten stammen aus den Stammdaten. Neue entstehen, wenn ein eigenes Rezept ein anderes Verhältnis nennt.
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

	// Bezeichnung des Verhältnisses, zum Beispiel "1+25".
	@Column(name = "label", nullable = false, length = 60)
	private String label;

	// Teile Konzentrat und Teile Wasser. Bei einigen Kodak-Entwicklern nennt die Quelle sie nicht.
	@Column(name = "parts_concentrate", precision = 6, scale = 2)
	private BigDecimal partsConcentrate;

	@Column(name = "parts_water", precision = 6, scale = 2)
	private BigDecimal partsWater;

	@Column(name = "application", nullable = false, length = 30)
	private String application;

	@Column(name = "source_id", nullable = false, length = 10)
	private String sourceId;

	@Column(name = "status", nullable = false, length = 30)
	private String status;

	// Anzeigename, zum Beispiel "Adonal 1+25" oder "Adofix Plus 1+5".
	// Nur Verdünnungen von Entwicklern und Fixierern haben einen.
	@Column(name = "display_name", length = 60)
	private String displayName;

	// JPA braucht einen Konstruktor ohne Parameter.
	protected Dilution() {
	}

	private Dilution(String id, Chemical chemical, int concentrate, int water) {
		String ratio = concentrate + "+" + water;
		this.id = id;
		this.chemical = chemical;
		this.label = ratio;
		this.partsConcentrate = BigDecimal.valueOf(concentrate);
		this.partsWater = BigDecimal.valueOf(water);
		this.application = "Film";
		// Q08 ist die Quelle "Eigene Praxis".
		this.sourceId = "Q08";
		this.status = "eigene Angabe";
		this.displayName = chemical.getShortName() + " " + ratio;
	}

	// Neue Verdünnung aus einem eigenen Rezept. Das Kürzel folgt dem Muster der Stammdaten.
	public static Dilution own(Chemical chemical, int concentrate, int water) {
		// Aus C-ADONAL wird V-ADONAL-1+100.
		String id = "V-" + chemical.getId().substring(2) + "-" + concentrate + "+" + water;
		return new Dilution(id, chemical, concentrate, water);
	}

	public String getId() {
		return id;
	}

	public Chemical getChemical() {
		return chemical;
	}

	public String getDisplayName() {
		return displayName;
	}

}
