package de.filmlab.recipe;

import java.math.BigDecimal;
import java.math.RoundingMode;

import de.filmlab.reference.AgitationScheme;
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

	// Art der Verarbeitung, zum Beispiel "Dose".
	@Column(name = "processing", nullable = false, length = 40)
	private String processing;

	// Kürzel der Quelle, aus der das Rezept stammt.
	@Column(name = "source_id", nullable = false, length = 10)
	private String sourceId;

	// Herkunft des Werts, zum Beispiel "Herstellerangabe" oder "eigene Angabe".
	@Column(name = "status", nullable = false, length = 30)
	private String status;

	// Kippschema, nach dem die Dose bewegt wird.
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "agitation_scheme_id", nullable = false)
	private AgitationScheme agitationScheme;

	// Faktor k, um den sich die Zeit je 10 °C ändert. Nur wenige Rezepte haben einen.
	@Column(name = "temperature_factor", precision = 4, scale = 2)
	private BigDecimal temperatureFactor;

	// Sagt, wie belastbar der Faktor ist, zum Beispiel "Annahme".
	@Column(name = "temperature_factor_status", length = 30)
	private String temperatureFactorStatus;

	// Quelle des Faktors k. Sie kann von der Quelle des Rezepts abweichen.
	@Column(name = "temperature_factor_source_id", length = 10)
	private String temperatureFactorSourceId;

	// Fixierer und Fixierzeit. Leer heißt, es gilt der eigene Standardablauf.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "fixer_dilution_id")
	private Dilution fixerDilution;

	@Column(name = "fix_minutes", precision = 5, scale = 2)
	private BigDecimal fixMinutes;

	// JPA braucht einen Konstruktor ohne Parameter, um Objekte aus Zeilen zu erzeugen.
	protected Recipe() {
	}

	// Neues eigenes Rezept. Werte, die das Formular nicht abfragt, sind hier festgelegt.
	// Der Faktor k ist freiwillig und darf null sein.
	static Recipe own(Film film, Dilution dilution, AgitationScheme agitationScheme, BigDecimal time20cMinutes,
			BigDecimal temperatureFactor, Dilution fixerDilution, BigDecimal fixMinutes) {
		Recipe recipe = new Recipe();
		recipe.film = film;
		recipe.dilution = dilution;
		recipe.agitationScheme = agitationScheme;
		recipe.time20cMinutes = time20cMinutes;
		recipe.fixerDilution = fixerDilution;
		recipe.fixMinutes = fixMinutes;
		recipe.processing = "Dose";
		// Q08 ist die Quelle "Eigene Praxis".
		recipe.sourceId = "Q08";
		recipe.status = "eigene Angabe";
		if (temperatureFactor != null) {
			recipe.temperatureFactor = temperatureFactor;
			recipe.temperatureFactorStatus = "Annahme";
			recipe.temperatureFactorSourceId = "Q08";
		}
		return recipe;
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

	// Die Tabellen speichern Minuten, zum Beispiel 6.75. Für Anzeige und Timer sind ganze Sekunden praktischer.
	// Ohne Angabe bleibt der Wert leer.
	static Integer toSeconds(BigDecimal minutes) {
		if (minutes == null) {
			return null;
		}
		return minutes.multiply(BigDecimal.valueOf(60)).setScale(0, RoundingMode.HALF_UP).intValueExact();
	}

	// Entwicklungszeit bei 20 °C in Sekunden.
	public Integer getTimeSeconds() {
		return toSeconds(time20cMinutes);
	}

	public AgitationScheme getAgitationScheme() {
		return agitationScheme;
	}

	public BigDecimal getTemperatureFactor() {
		return temperatureFactor;
	}

	public boolean isTemperatureFactorAssumed() {
		return "Annahme".equals(temperatureFactorStatus);
	}

	public Dilution getFixerDilution() {
		return fixerDilution;
	}

	public BigDecimal getFixMinutes() {
		return fixMinutes;
	}

	// Eigene Rezepte erkennt man am Status. Alle anderen stammen aus Herstellerunterlagen.
	public boolean isOwn() {
		return "eigene Angabe".equals(status);
	}

}
