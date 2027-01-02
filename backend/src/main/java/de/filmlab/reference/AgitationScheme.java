package de.filmlab.reference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Ein Kippschema (Tabelle agitation_scheme). Es beschreibt, wie die Dose während der Entwicklung bewegt wird.
 * Die Klasse bildet nur die Spalten ab, die die Anwendung zurzeit liest.
 */
@Entity
@Table(name = "agitation_scheme")
public class AgitationScheme {

	@Id
	private String id;

	// Kurzfassung für die Detailansicht.
	@Column(name = "short_text", length = 120)
	private String shortText;

	// JPA braucht einen Konstruktor ohne Parameter.
	protected AgitationScheme() {
	}

	public String getId() {
		return id;
	}

	public String getShortText() {
		return shortText;
	}

}
