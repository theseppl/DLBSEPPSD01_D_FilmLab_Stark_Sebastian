package de.filmlab.recipe;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit-Test der Eingabeprüfung (F-07). Er braucht weder Spring noch eine Datenbank.
 */
class RecipeInputCheckTest {

	// Vollständige und gültige Eingaben. Die Tests ändern jeweils einen Wert.
	private static RecipeInput input(String dilution, String time, String temperatureFactor) {
		return new RecipeInput("F-TRIX400", "C-ADONAL", dilution, time, temperatureFactor, "K-EIGEN-30-60",
				"C-ADOFIX-PLUS", "1+5", "3:00");
	}

	@Test
	void validInputHasNoErrors() {
		assertThat(RecipeInputCheck.check(input("1+25", "7:00", "1,8"))).isEmpty();
	}

	@Test
	void temperatureFactorIsOptional() {
		assertThat(RecipeInputCheck.check(input("1+25", "7:00", ""))).isEmpty();
	}

	@Test
	void emptyFormReportsEveryRequiredField() {
		RecipeInput empty = new RecipeInput("", "", "", "", "", "", "", "", null);

		Map<String, String> errors = RecipeInputCheck.check(empty);

		assertThat(errors).containsOnlyKeys("filmId", "developerId", "dilution", "time", "agitationSchemeId",
				"fixerId", "fixerDilution", "fixTime");
	}

	// Jeder Wert aus der Liste ist kein Verhältnis und muss abgelehnt werden.
	@ParameterizedTest
	@ValueSource(strings = { "25", "1:25", "1+", "+25", "0+25", "1,5+25", "eins+25" })
	void dilutionMustBeARatio(String dilution) {
		assertThat(RecipeInputCheck.check(input(dilution, "7:00", ""))).containsOnlyKeys("dilution");
	}

	@ParameterizedTest
	@ValueSource(strings = { "7", "7,5", "7:5", "7:60", "0:00", "100:00", "-7:00" })
	void timeMustBeMinutesAndSeconds(String time) {
		assertThat(RecipeInputCheck.check(input("1+25", time, ""))).containsOnlyKeys("time");
	}

	@ParameterizedTest
	@ValueSource(strings = { "0,9", "5,1", "18", "abc", "-2" })
	void temperatureFactorMustBeBetweenOneAndFive(String factor) {
		assertThat(RecipeInputCheck.check(input("1+25", "7:00", factor))).containsOnlyKeys("temperatureFactor");
	}

	// Links steht die Eingabe, rechts die erwarteten Minuten.
	@ParameterizedTest
	@CsvSource({ "7:00, 7.00", "5:30, 5.50", "7:10, 7.17", "0:30, 0.50" })
	void timeIsConvertedToMinutes(String text, BigDecimal minutes) {
		assertThat(RecipeInputCheck.parseMinutes(text).orElseThrow()).isEqualByComparingTo(minutes);
	}

	// Die Datenbank speichert Minuten mit zwei Stellen. Beim Zurückrechnen muss jede Sekunde erhalten bleiben.
	@Test
	void everySecondSurvivesTheConversion() {
		for (int seconds = 1; seconds < 100 * 60; seconds++) {
			String text = String.format("%d:%02d", seconds / 60, seconds % 60);

			BigDecimal minutes = RecipeInputCheck.parseMinutes(text).orElseThrow();

			assertThat(Recipe.toSeconds(minutes)).isEqualTo(seconds);
		}
	}

}
