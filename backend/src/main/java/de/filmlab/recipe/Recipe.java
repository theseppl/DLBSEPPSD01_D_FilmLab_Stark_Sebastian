package de.filmlab.recipe;

import java.math.BigDecimal;
import java.math.RoundingMode;

import de.filmlab.reference.Dilution;
import de.filmlab.reference.Film;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Ein Entwicklungsrezept.
 * Jedes Objekt dieser Klasse entspricht einer Zeile der Tabelle recipe.
 * Die Spalten legt die Flyway-Migration V4 fest, diese Klasse muss dazu passen.
 */
// Entity heißt, JPA verwaltet die Objekte dieser Klasse und speichert sie in einer Tabelle.
@Entity
@Table(name = "recipe")
public class Recipe {

	// Schlüssel der Zeile. Die Datenbank vergibt ihn beim Speichern selbst (Identity-Spalte).
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Kürzel aus der Fachdatenmappe. Selbst angelegte Rezepte haben keines.
	@Column(name = "code", length = 50)
	private String code;

	// Viele Rezepte gehören zu einem Film (n zu 1). LAZY heißt, der Film wird erst geladen, wenn er gebraucht wird.
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "film_id", nullable = false)
	private Film film;

	// Entwickler in seiner Verdünnung.
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "dilution_id", nullable = false)
	private Dilution dilution;

	// Belichtungsindex, mit dem der Film belichtet wurde. Manche Quellen nennen keinen.
	@Column(name = "ei")
	private Integer ei;

	// Um wie viele Blenden der Film gepusht wird. 0 bedeutet normale Entwicklung.
	@Column(name = "push_stops", nullable = false)
	private int pushStops;

	// Entwicklungszeit bei 20 °C in Minuten. BigDecimal rechnet ohne Rundungsfehler.
	@Column(name = "time_20c_minutes", precision = 5, scale = 2)
	private BigDecimal time20cMinutes;

	// Herkunft des Werts, zum Beispiel "Herstellerangabe" oder "eigene Angabe".
	@Column(name = "status", nullable = false, length = 30)
	private String status;

	// JPA braucht einen Konstruktor ohne Parameter, um Objekte aus Zeilen zu erzeugen.
	protected Recipe() {
	}

	public Long getId() {
		return id;
	}

	public String getCode() {
		return code;
	}

	public Film getFilm() {
		return film;
	}

	public Dilution getDilution() {
		return dilution;
	}

	public Integer getEi() {
		return ei;
	}

	public int getPushStops() {
		return pushStops;
	}

	// Die Tabelle speichert Minuten, zum Beispiel 6.75. Für Anzeige und Timer sind ganze Sekunden praktischer.
	// Ohne Zeit bei 20 °C bleibt der Wert leer.
	public Integer getTimeSeconds() {
		if (time20cMinutes == null) {
			return null;
		}
		return time20cMinutes.multiply(BigDecimal.valueOf(60)).setScale(0, RoundingMode.HALF_UP).intValueExact();
	}

	// Eigene Rezepte erkennt man am Status. Alle anderen stammen aus Herstellerunterlagen.
	public boolean isOwn() {
		return "eigene Angabe".equals(status);
	}

}
