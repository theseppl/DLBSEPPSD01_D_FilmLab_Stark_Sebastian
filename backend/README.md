# FilmLab Backend

REST-Schnittstelle der Anwendung, gebaut mit Spring Boot 4 und Java 21. Das Backend enthält die Fachlogik und liefert im Betrieb auch die gebaute Oberfläche des Frontends aus. Der aktuelle Stand bietet einen Statusendpunkt, eine angebundene Datenbank mit Flyway, die Stammdaten und Rezepte aus der Fachdatenmappe und Schnittstellen für die Rezeptliste, die Detailansicht sowie das Anlegen und Löschen eigener Rezepte. Weitere fachliche Schnittstellen folgen mit den nächsten Tickets.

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

Im Code greift die Anwendung mit JPA (Hibernate und Spring Data JPA) auf die Tabellen zu. Tabellen, die die Anwendung liest oder schreibt, haben eine Entity-Klasse und ein Repository. Die Stammdaten bekommen diese Klassen, sobald eine Funktion sie braucht. Hibernate prüft beim Start nur, ob die Entity-Klassen zu den Tabellen passen (`ddl-auto=validate`). Angelegt und geändert werden die Tabellen allein von Flyway.

### Stammdaten und Rezepte

Die Migration V2 legt die Tabellen an, V3 füllt sie mit den Werten aus den Datenblättern und der eigenen Praxis (Stand 10.12.2026). V4 ersetzt die einfache Rezepttabelle aus V1 durch `recipe` und `time_temperature`, V5 füllt beide. V6 ergänzt am Rezept den Fixierer und eigene Statusangaben für den Belichtungsindex und den Temperaturfaktor k, weil beide bei einigen Rezepten Annahmen sind. V7 ergänzt eine Kurzfassung je Kippschema für die Anzeige. V8 gibt Entwicklern und Fixierern einen Kurznamen für die Auswahllisten. Legt jemand ein eigenes Rezept mit einem neuen Mischverhältnis an, entsteht eine weitere Zeile in `dilution`. Die Zeilenzahlen unten gelten für den Stand nach den Migrationen. Jede Zeile außer in `source` verweist auf ihre Quelle und nennt in `status` die Herkunft des Werts, zum Beispiel Herstellerangabe oder Annahme. Diese Angaben belegen die Fachdaten in der Datenbank. Die Schnittstelle gibt nur weiter, ob ein Wert geschätzt ist.

| Tabelle | Inhalt | Zeilen |
|---|---|---|
| source | Quellen der Werte | 8 |
| film | Filme | 22 |
| chemical | Entwickler, Fixierer, Netzmittel und weitere Chemie | 14 |
| dilution | Verdünnungen je Chemikalie | 14 |
| agitation_scheme | Kippschemata | 4 |
| process_step | Schritte vom Entwickeln bis zum Trocknen | 12 |
| domain_rule | Fachregeln mit Grenzwerten | 16 |
| recipe | Rezepte aus Film, Entwickler, Kippschema und Zeit bei 20 °C | 64 |
| time_temperature | Entwicklungszeiten je Temperatur | 122 |

## Schnittstelle

| Anfrage | Antwort |
|---|---|
| `GET /api/health` | `{"status":"ok","service":"filmlab-backend"}` |
| `GET /api/recipes` | Liste aller Rezepte als JSON mit `id`, `film`, `developer`, `ei`, `pushStops`, `temperatureC`, `timeSeconds` und `origin` (own oder manufacturer) |
| `GET /api/recipes/{id}` | Ein Rezept mit `id`, `origin`, `title`, `film`, `iso`, `developer`, `pushStops`, `ei`, `temperatureC`, `timeSeconds`, `temperatureFactor`, `temperatureFactorAssumed`, `agitation` und `fixer`. Eine unbekannte Nummer ergibt Status 404. |
| `GET /api/recipes/options` | Auswahllisten des Formulars mit `films`, `developers`, `agitationSchemes` und `fixers`, jeder Eintrag mit `id` und `label` |
| `POST /api/recipes` | Legt ein eigenes Rezept an. Der Körper enthält `filmId`, `developerId`, `dilution`, `time`, `temperatureFactor`, `agitationSchemeId`, `fixerId`, `fixerDilution` und `fixTime` als Text. Antwort 201 mit `id`, bei fehlerhaften Eingaben 400 mit einer Meldung je Feld unter `errors`. |
| `DELETE /api/recipes/{id}` | Löscht ein eigenes Rezept. Antwort 204, bei einem Herstellerrezept 403 und bei unbekannter Nummer 404. |

Der Health-Endpunkt zeigt, dass die Anwendung läuft. Render nutzt ihn als Health Check. In der Rezeptliste stehen die eigenen Rezepte oben, das neueste zuerst. Danach folgen Filme aus dem eigenen Bestand, der Rest ist nach Film, Push und Entwickler sortiert. Steht an einem Rezept kein Fixierer, liefert die Detailansicht den Fixierschritt aus dem eigenen Standardablauf. Das Bearbeiten folgt mit einem eigenen Ticket. Beim Anlegen gelten diese Regeln. Film, Entwickler, Verdünnung, Grundzeit, Kippschema, Fixierer, dessen Verdünnung und die Fixierzeit sind Pflicht. Verhältnisse werden als `1+25` geschrieben, Zeiten als `7:00`. Der Temperaturfaktor k ist freiwillig, liegt zwischen 1 und 5 und gilt als Annahme. Quelle ist immer die eigene Praxis.

Ausprobieren lässt sich die Schnittstelle bei laufendem Backend im Terminal.

```
curl http://localhost:8080/api/recipes
```

## Aufbau

| Pfad | Inhalt |
|---|---|
| pom.xml | Bauplan mit Abhängigkeiten, Java-Version und Maven-Plugins |
| src/main/java/de/filmlab/FilmlabBackendApplication.java | Startpunkt der Anwendung |
| src/main/java/de/filmlab/health/HealthController.java | Endpunkt GET /api/health |
| src/main/java/de/filmlab/recipe | Rezepte mit Entity Recipe, RecipeRepository und RecipeController. RecipeService stellt die Detailansicht zusammen, RecipeFormService legt Rezepte an, RecipeInputCheck prüft die Eingaben |
| src/main/java/de/filmlab/reference | Entities und Repositories für die Stammdaten (Film, Chemical, Dilution, AgitationScheme, ProcessStep) |
| src/main/resources/application.properties | Einstellungen der Anwendung, dazu die Verbindung zur Datenbank |
| src/main/resources/db/migration | Flyway-Migrationen für den Aufbau der Datenbank |
| src/test/java/de/filmlab | Tests des Backends |
| src/test/resources/application-test.properties | Einstellungen im Profil test, die Tests nutzen die Datenbank filmlab_test |
| mvnw und .mvn | Maven Wrapper |

## Tests

Die Tests nutzen JUnit und Spring Boot Test. Tests mit Datenbank laufen im Profil test gegen die Datenbank filmlab_test, die lokal vorhanden sein muss.

- HealthControllerTest prüft den Endpunkt mit einer simulierten Anfrage im Speicher. Dabei läuft kein echter Server.
- FilmlabBackendApplicationTests prüft, dass die Anwendung startet.
- FlywayMigrationTest prüft gegen die Testdatenbank, dass Flyway die Migrationen ausgeführt und die Rezepttabellen angelegt hat.
- ReferenceDataTest prüft, dass alle Stammdaten, Rezepte und Zeitpunkte vorhanden sind und die Datenbank Zeilen mit unbekannter Quelle oder unbekanntem Status ablehnt.
- RecipeRepositoryTest prüft, dass die Rezepte mit Film und Entwickler geladen werden und das eigene Rezept oben steht.
- RecipeControllerTest ist ein Integrationstest der Rezept-Schnittstelle. Er läuft mit der ganzen Anwendung und der Testdatenbank und prüft die Anzahl der Einträge, die Werte der Liste und der Detailansicht und die Antwort bei unbekannter Nummer.
- RecipeInputCheckTest ist ein Unit-Test der Eingabeprüfung ohne Spring und Datenbank.
- RecipeFormTest ist ein Integrationstest zum Anlegen. Er prüft die Auswahllisten, das gespeicherte Rezept, die Wiederverwendung und Neuanlage von Verdünnungen und die Ablehnung fehlerhafter Eingaben.
- RecipeDeleteTest ist ein Integrationstest zum Löschen. Eigene Rezepte verschwinden, Herstellerrezepte bleiben erhalten.
- RecipeServiceTest prüft, dass die Detailansicht die Werte aus dem Wireframe liefert, ein geschätzter Faktor k gekennzeichnet ist, der richtige Fixierer erscheint und jedes Rezept ein Kippschema hat.

Tests, die Daten schreiben, laufen in einer Transaktion, die am Ende zurückgerollt wird. In der Testdatenbank bleiben deshalb keine Daten zurück.

## Zusammenspiel mit dem Frontend

Im Entwicklungsmodus leitet der Vite-Server des Frontends Anfragen an /api an dieses Backend auf Port 8080 weiter. Das Backend muss dafür laufen, siehe [frontend/README.md](../frontend/README.md).
