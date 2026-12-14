# FilmLab Backend

REST-Schnittstelle der Anwendung, gebaut mit Spring Boot 4 und Java 21. Das Backend enthält die Fachlogik und liefert später auch die gebaute Oberfläche des Frontends aus. Der aktuelle Stand bietet einen Statusendpunkt und eine angebundene Datenbank mit Flyway. Fachliche Schnittstellen folgen mit den nächsten Tickets.

## Befehle

Alle Befehle laufen im Ordner backend. Voraussetzungen sind Java 21 und eine laufende lokale Datenbank (siehe Abschnitt Datenbank). Maven muss nicht installiert sein, weil der Maven Wrapper (`mvnw`) die passende Version selbst lädt.

| Befehl | Wirkung |
|---|---|
| `./mvnw spring-boot:run` | Startet das Backend auf Port 8080 |
| `./mvnw test` | Führt alle Tests aus |
| `./mvnw package` | Führt die Tests aus und baut die ausführbare Jar-Datei im Ordner target |

## Datenbank

Das Backend nutzt PostgreSQL 18. Lokal laufen zwei Datenbanken, filmlab für die Entwicklung und filmlab_test für die Tests. Die Einrichtung mit Homebrew geht so.

```
brew install postgresql@18
brew services start postgresql@18
createdb filmlab
createdb filmlab_test
```

Die Programme `psql` und `createdb` liegen bei Homebrew im Ordner `/opt/homebrew/opt/postgresql@18/bin`, der dafür in den PATH gehört.

Die Verbindung kommt aus Umgebungsvariablen. Ohne gesetzte Variablen gilt die lokale Entwicklungsdatenbank. Zugangsdaten gehören nie ins Repository.

| Variable | Bedeutung | Standardwert lokal |
|---|---|---|
| DATABASE_URL | JDBC-Adresse der Datenbank | jdbc:postgresql://localhost:5432/filmlab |
| DATABASE_USER | Benutzer | Benutzername des Betriebssystems |
| DATABASE_PASSWORD | Passwort | leer |
| TEST_DATABASE_URL | JDBC-Adresse für die Tests | jdbc:postgresql://localhost:5432/filmlab_test |

Der Aufbau der Datenbank steht in SQL-Dateien unter `src/main/resources/db/migration`. Flyway führt sie beim Start in der Reihenfolge ihrer Versionsnummer aus und merkt sich das in der Tabelle `flyway_schema_history`. Eine ausgeführte Datei wird nie geändert, Änderungen kommen als neue Datei mit der nächsten Versionsnummer.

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
| src/main/resources/application.properties | Einstellungen der Anwendung, dazu die Verbindung zur Datenbank |
| src/main/resources/db/migration | Flyway-Migrationen für den Aufbau der Datenbank |
| src/test/java/de/filmlab | Tests des Backends |
| src/test/resources/application-test.properties | Einstellungen im Profil test, die Tests nutzen die Datenbank filmlab_test |
| mvnw und .mvn | Maven Wrapper |

## Tests

Die Tests nutzen JUnit 5 und Spring Boot Test. Tests mit Datenbank laufen im Profil test gegen die Datenbank filmlab_test, die lokal vorhanden sein muss.

- HealthControllerTest prüft den Endpunkt mit einer simulierten Anfrage im Speicher. Dabei läuft kein echter Server.
- FilmlabBackendApplicationTests prüft, dass die Anwendung startet.
- FlywayMigrationTest prüft gegen die Testdatenbank, dass Flyway die Migrationen ausgeführt und die Tabelle recipe angelegt hat.

## Zusammenspiel mit dem Frontend

Im Entwicklungsmodus leitet der Vite-Server des Frontends Anfragen an /api an dieses Backend auf Port 8080 weiter. Das Backend muss dafür laufen, siehe [frontend/README.md](../frontend/README.md).
