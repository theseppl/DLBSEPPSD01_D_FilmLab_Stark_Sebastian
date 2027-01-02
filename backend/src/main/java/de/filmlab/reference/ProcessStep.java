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
 * Ein Schritt eines Ablaufs (Tabelle process_step), zum Beispiel das Fixieren.
 * Die Klasse bildet nur die Spalten ab, die die Anwendung zurzeit liest.
 */
@Entity
@Table(name = "process_step")
public class ProcessStep {

	@Id
	private String id;

	// Verdünnung der Chemikalie. Beim Trocknen gibt es keine.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "dilution_id")
	private Dilution dilution;

	// Dauer in Minuten von bis.
	@Column(name = "minutes_from", precision = 5, scale = 2)
	private BigDecimal minutesFrom;

	@Column(name = "minutes_to", precision = 5, scale = 2)
	private BigDecimal minutesTo;

	// JPA braucht einen Konstruktor ohne Parameter.
	protected ProcessStep() {
	}

	public Dilution getDilution() {
		return dilution;
	}

	public BigDecimal getMinutesFrom() {
		return minutesFrom;
	}

	public BigDecimal getMinutesTo() {
		return minutesTo;
	}

}
