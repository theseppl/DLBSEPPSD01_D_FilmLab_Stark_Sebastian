package de.filmlab;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Prüft, dass die ganze Anwendung startet.
 * SpringBootTest baut den kompletten Spring-Kontext auf.
 * Schlägt das fehl, ist irgendwo die Konfiguration fehlerhaft.
 */
@SpringBootTest
class FilmlabBackendApplicationTests {

	// Der Test enthält keinen eigenen Code und besteht, wenn der Kontext ohne Fehler startet.
	@Test
	void contextLoads() {
	}

}
