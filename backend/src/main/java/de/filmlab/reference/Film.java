package de.filmlab.reference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Ein Film aus den Stammdaten (Tabelle film).
 * Die Klasse bildet nur die Spalten ab, die die Anwendung zurzeit liest.
 */
@Entity
@Table(name = "film")
public class Film {

	// Kürzel als Schlüssel, zum Beispiel F-TRIX400. Es kommt aus den Daten und wird nicht von der Datenbank vergeben.
	@Id
	private String id;

	@Column(name = "manufacturer", nullable = false, length = 60)
	private String manufacturer;

	@Column(name = "name", nullable = false, length = 100)
	private String name;

	// Nennempfindlichkeit. Nicht jede Quelle nennt sie.
	@Column(name = "iso")
	private Integer iso;

	// Sagt, ob der Film im eigenen Bestand ist.
	@Column(name = "own_stock", nullable = false)
	private boolean ownStock;

	// JPA braucht einen Konstruktor ohne Parameter.
	protected Film() {
	}

	public String getId() {
		return id;
	}

	public String getManufacturer() {
		return manufacturer;
	}

	public String getName() {
		return name;
	}

	public Integer getIso() {
		return iso;
	}

}
