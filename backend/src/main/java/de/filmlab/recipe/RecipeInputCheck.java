package de.filmlab.recipe;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Prüft die Eingaben eines Rezepts und wandelt Texte in Zahlen um (F-07).
 * Die Klasse braucht weder Spring noch eine Datenbank und lässt sich deshalb einzeln testen.
 * Ob ein gewählter Film oder Entwickler wirklich existiert, prüft erst der RecipeFormService.
 */
final class RecipeInputCheck {

	// Verhältnis aus Teilen Konzentrat und Teilen Wasser.
	record Ratio(int concentrate, int water) {
	}

	// Reguläre Ausdrücke beschreiben, wie ein gültiger Text aussieht. \\d steht für eine Ziffer.
	private static final Pattern RATIO = Pattern.compile("(\\d{1,3})\\s*\\+\\s*(\\d{1,3})");

	private static final Pattern TIME = Pattern.compile("(\\d{1,2}):([0-5]\\d)");

	private static final Pattern FACTOR = Pattern.compile("\\d([.,]\\d{1,2})?");

	private RecipeInputCheck() {
	}

	// Verhältnis wie "1+25". Ohne Konzentrat gibt es keine Lösung, Wasser darf 0 sein (unverdünnt).
	static Optional<Ratio> parseRatio(String text) {
		Matcher matcher = RATIO.matcher(clean(text));
		if (!matcher.matches() || Integer.parseInt(matcher.group(1)) == 0) {
			return Optional.empty();
		}
		return Optional.of(new Ratio(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2))));
	}

	// Zeit wie "7:00". Das Ergebnis sind Minuten mit zwei Nachkommastellen, so wie die Datenbank sie speichert.
	static Optional<BigDecimal> parseMinutes(String text) {
		Matcher matcher = TIME.matcher(clean(text));
		if (!matcher.matches()) {
			return Optional.empty();
		}
		int seconds = Integer.parseInt(matcher.group(1)) * 60 + Integer.parseInt(matcher.group(2));
		if (seconds == 0) {
			return Optional.empty();
		}
		return Optional.of(BigDecimal.valueOf(seconds).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
	}

	// Faktor k mit Komma oder Punkt. Werte außerhalb von 1 bis 5 gelten als Tippfehler.
	static Optional<BigDecimal> parseFactor(String text) {
		String value = clean(text);
		if (!FACTOR.matcher(value).matches()) {
			return Optional.empty();
		}
		BigDecimal factor = new BigDecimal(value.replace(',', '.'));
		if (factor.compareTo(BigDecimal.ONE) < 0 || factor.compareTo(BigDecimal.valueOf(5)) > 0) {
			return Optional.empty();
		}
		return Optional.of(factor);
	}

	// Prüft Pflichtfelder und Formate. Das Ergebnis nennt je fehlerhaftem Feld eine Meldung.
	// Ein leeres Ergebnis heißt, alles ist in Ordnung.
	static Map<String, String> check(RecipeInput input) {
		Map<String, String> errors = new LinkedHashMap<>();
		if (clean(input.filmId()).isEmpty()) {
			errors.put("filmId", "Bitte einen Film wählen.");
		}
		if (clean(input.developerId()).isEmpty()) {
			errors.put("developerId", "Bitte einen Entwickler wählen.");
		}
		if (parseRatio(input.dilution()).isEmpty()) {
			errors.put("dilution", "Bitte als Verhältnis angeben, zum Beispiel 1+25.");
		}
		if (parseMinutes(input.time()).isEmpty()) {
			errors.put("time", "Bitte in Minuten und Sekunden angeben, zum Beispiel 7:00.");
		}
		if (!clean(input.temperatureFactor()).isEmpty() && parseFactor(input.temperatureFactor()).isEmpty()) {
			errors.put("temperatureFactor", "Bitte eine Zahl von 1 bis 5 angeben oder das Feld leer lassen.");
		}
		if (clean(input.agitationSchemeId()).isEmpty()) {
			errors.put("agitationSchemeId", "Bitte ein Kippschema wählen.");
		}
		if (clean(input.fixerId()).isEmpty()) {
			errors.put("fixerId", "Bitte einen Fixierer wählen.");
		}
		if (parseRatio(input.fixerDilution()).isEmpty()) {
			errors.put("fixerDilution", "Bitte als Verhältnis angeben, zum Beispiel 1+5.");
		}
		if (parseMinutes(input.fixTime()).isEmpty()) {
			errors.put("fixTime", "Bitte in Minuten und Sekunden angeben, zum Beispiel 3:00.");
		}
		return errors;
	}

	// Fehlende Werte zählen wie leere, Leerzeichen am Rand werden entfernt.
	private static String clean(String text) {
		return text == null ? "" : text.strip();
	}

}
