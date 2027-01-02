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

	// Kurzer Name wie "Adonal". Nur Entwickler und Fixierer haben einen.
	@Column(name = "short_name", length = 40)
	private String shortName;

	// Art der Chemikalie, zum Beispiel "Entwickler" oder "Fixierer".
	@Column(name = "kind", nullable = false, length = 30)
	private String kind;

	@Column(name = "own_stock", nullable = false)
	private boolean ownStock;

	// JPA braucht einen Konstruktor ohne Parameter.
	protected Chemical() {
	}

	public String getId() {
		return id;
	}

	public String getManufacturer() {
		return manufacturer;
	}

	public String getShortName() {
		return shortName;
	}

	public String getKind() {
		return kind;
	}

}
