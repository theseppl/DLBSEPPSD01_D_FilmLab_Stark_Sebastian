package de.filmlab.recipe;

import java.util.Map;

/**
 * Wird geworfen, wenn die Eingaben eines Rezepts fehlerhaft sind.
 * Der RecipeController macht daraus die Antwort mit Status 400.
 */
public class InvalidRecipeException extends RuntimeException {

	// Feldname und Meldung, zum Beispiel "time" und "Bitte in Minuten ...".
	private final transient Map<String, String> errors;

	public InvalidRecipeException(Map<String, String> errors) {
		super("Ungültige Eingaben " + errors.keySet());
		this.errors = errors;
	}

	public Map<String, String> getErrors() {
		return errors;
	}

}
