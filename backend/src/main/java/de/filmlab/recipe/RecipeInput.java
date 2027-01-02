package de.filmlab.recipe;

/**
 * Eingaben des Formulars, so wie das Frontend sie schickt.
 * Alle Werte kommen als Text an. RecipeInputCheck prüft sie und wandelt sie um.
 */
public record RecipeInput(
		String filmId,
		String developerId,
		// Verhältnis wie "1+25".
		String dilution,
		// Zeit bei 20 °C wie "7:00".
		String time,
		// Freiwillig, zum Beispiel "1,8".
		String temperatureFactor,
		String agitationSchemeId,
		String fixerId,
		String fixerDilution,
		String fixTime) {
}
