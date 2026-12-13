package de.filmlab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Startpunkt des Backends.
 * Die Annotation SpringBootApplication schaltet die automatische Konfiguration ein.
 * Spring findet dadurch alle Klassen in diesem Paket und darunter selbst.
 */
@SpringBootApplication
public class FilmlabBackendApplication {

	// Startet die Anwendung samt eingebettetem Webserver (Tomcat).
	public static void main(String[] args) {
		SpringApplication.run(FilmlabBackendApplication.class, args);
	}

}
