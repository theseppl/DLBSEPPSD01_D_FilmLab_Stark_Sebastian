package de.filmlab.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Statusabfrage des Backends.
 * Der Endpunkt zeigt, dass die Anwendung läuft.
 * Render kann ihn später als Health Check nutzen.
 */
// RestController heißt, die Klasse beantwortet Web-Anfragen und liefert die Rückgabe als JSON.
@RestController
public class HealthController {

	// Beantwortet GET /api/health mit einer kleinen JSON-Antwort.
	@GetMapping("/api/health")
	public HealthResponse health() {
		return new HealthResponse("ok", "filmlab-backend");
	}

	// Aufbau der Antwort. Spring macht daraus {"status":"ok","service":"filmlab-backend"}.
	public record HealthResponse(String status, String service) {
	}

}
