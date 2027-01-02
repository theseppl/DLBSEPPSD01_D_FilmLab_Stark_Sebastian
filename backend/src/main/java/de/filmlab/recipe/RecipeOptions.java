package de.filmlab.recipe;

import java.util.List;

/**
 * Inhalt der Auswahllisten im Formular.
 */
public record RecipeOptions(
		List<Choice> films,
		List<Choice> developers,
		List<Choice> agitationSchemes,
		List<Choice> fixers) {

	// Ein Eintrag. id geht beim Speichern an das Backend, label ist der sichtbare Text.
	public record Choice(String id, String label) {
	}

}
