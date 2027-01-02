package de.filmlab.recipe;

import java.math.BigDecimal;

/**
 * Antwort der Schnittstelle für die Detailansicht eines Rezepts.
 * Ein record ist eine Klasse, die nur Daten hält. Konstruktor und Lesemethoden erzeugt Java selbst.
 */
public record RecipeDetail(
		Long id,
		// "own" oder "manufacturer".
		String origin,
		// Überschrift ohne Herstellernamen, zum Beispiel "TRI-X 400 / Adonal 1+25".
		String title,
		String film,
		// Leer, wenn die Quelle keine Empfindlichkeit nennt.
		Integer iso,
		String developer,
		// Um wie viele Blenden gepusht wird. 0 bedeutet normale Entwicklung.
		int pushStops,
		// Wert, mit dem belichtet wurde. Die Oberfläche zeigt ihn nur bei Push-Rezepten.
		Integer ei,
		int temperatureC,
		// Leer, wenn die Quelle bei 20 °C keine Zeit nennt.
		Integer timeSeconds,
		// Leer, wenn für das Rezept kein Faktor k festgelegt ist.
		BigDecimal temperatureFactor,
		// Wahr, wenn k nur geschätzt ist.
		boolean temperatureFactorAssumed,
		// Kippschema in Kurzfassung.
		String agitation,
		Fixer fixer) {

	// Fixierer mit seiner Zeit von bis. Bei einer festen Zeit sind beide Werte gleich.
	public record Fixer(String name, Integer secondsFrom, Integer secondsTo) {
	}

}
