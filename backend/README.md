# FilmLab Backend

REST-Schnittstelle der Anwendung, gebaut mit Spring Boot 4 und Java 21. Das Backend enthält die Fachlogik und liefert später auch die gebaute Oberfläche des Frontends aus. Der aktuelle Stand bietet einen Statusendpunkt. Datenbank und weitere Schnittstellen folgen mit den nächsten Tickets.

## Befehle

Alle Befehle laufen im Ordner backend. Voraussetzung ist Java 21. Maven muss nicht installiert sein, weil der Maven Wrapper (`mvnw`) die passende Version selbst lädt.

| Befehl | Wirkung |
|---|---|
| `./mvnw spring-boot:run` | Startet das Backend auf Port 8080 |
| `./mvnw test` | Führt alle Tests aus |
| `./mvnw package` | Führt die Tests aus und baut die ausführbare Jar-Datei im Ordner target |

## Schnittstelle

| Anfrage | Antwort |
|---|---|
| `GET /api/health` | `{"status":"ok","service":"filmlab-backend"}` |

Der Endpunkt zeigt, dass die Anwendung läuft. Render kann ihn später als Health Check nutzen.

## Aufbau

| Pfad | Inhalt |
|---|---|
| pom.xml | Bauplan mit Abhängigkeiten, Java-Version und Maven-Plugins |
| src/main/java/de/filmlab/FilmlabBackendApplication.java | Startpunkt der Anwendung |
| src/main/java/de/filmlab/health/HealthController.java | Endpunkt GET /api/health |
| src/main/resources/application.properties | Einstellungen der Anwendung |
| src/test/java/de/filmlab | Tests des Backends |
| mvnw und .mvn | Maven Wrapper |

## Tests

Die Tests nutzen JUnit 5 und Spring Boot Test.

- HealthControllerTest prüft den Endpunkt mit einer simulierten Anfrage im Speicher. Dabei läuft kein echter Server.
- FilmlabBackendApplicationTests prüft, dass die Anwendung startet.

## Zusammenspiel mit dem Frontend

Im Entwicklungsmodus leitet der Vite-Server des Frontends Anfragen an /api an dieses Backend auf Port 8080 weiter. Das Backend muss dafür laufen, siehe [frontend/README.md](../frontend/README.md).
