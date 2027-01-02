# FilmLab

Webanwendung als Assistent für die Entwicklung analoger Schwarz-Weiß-Filme. Das Projekt entsteht im Kurs Projekt Software Development (DLBSEPPSD01_D) an der IU Internationale Hochschule.

## Zweck

FilmLab begleitet Nutzerinnen und Nutzer bei der Filmentwicklung am Entwicklungstank. Die Anwendung verwaltet Rezepte, berechnet Ansatz und Entwicklungszeit in Abhängigkeit von der Temperatur, führt mit Timer und Signalen Schritt für Schritt durch den Ablauf und speichert am Ende ein Protokoll. Die Bedienung ist auf das Handy ausgelegt, die Anwendung läuft mit denselben Funktionen auch am Rechner.

## Status

Das Projekt befindet sich in Iteration 2 (Rezepte). Backend und Frontend laufen lokal, und das Datenbankschema wird mit Flyway verwaltet. Filme, Chemikalien, Rezepte und Entwicklungszeiten aus den Datenblättern liegen mit Quelle und Status in der Datenbank. Die Oberfläche zeigt die Rezepte als Liste mit Film, Entwickler, Temperatur, Zeit und Herkunft. Die Liste lässt sich nach Film oder Entwickler durchsuchen und nach Herkunft filtern. Die Startansicht zeigt zwei Rezepte, die übrigen lassen sich aufklappen. Eine Fußleiste führt zu den Rezepten und zu den Protokollen, deren Speicherung später folgt. Ein Antippen öffnet die Detailansicht mit Grundzeit, Kippschema und Fixierer. Geschätzte Werte sind dort als Annahme gekennzeichnet. Eigene Rezepte lassen sich über ein Formular anlegen, das Backend prüft die Eingaben. Nach einer Sicherheitsfrage lassen sie sich wieder löschen. Das Bearbeiten folgt. Ein Dockerfile baut Oberfläche und Backend zu einem Image. Eine Pipeline mit GitHub Actions prüft Frontend und Backend bei jedem Pull Request. Die Anwendung läuft bei Render mit der Datenbank bei Neon und ist über HTTPS erreichbar. Dieser Abschnitt wird mit jeder Iteration aktualisiert.

## Technik

| Bereich | Umsetzung |
|---|---|
| Frontend | React, React Router, TypeScript, Vite, CSS Modules |
| Backend | Spring Boot 4 mit Java 21, REST-Schnittstelle |
| Datenbank | PostgreSQL (Neon), JPA, Flyway-Migrationen |
| Tests | JUnit, Spring Boot Test, Vitest, React Testing Library, geplant ein End-to-End-Test mit Playwright |
| Build und Pipeline | Maven, Docker, GitHub Actions |
| Betrieb | Render (Web Service mit Docker, Region Frankfurt) |

## Aufbau des Repositorys

| Ordner | Inhalt |
|---|---|
| backend | Spring-Boot-Anwendung |
| frontend | React-Anwendung |
| docs | Konzept, Diagramme, Planung und Definition of Done |

## Lokal starten

Voraussetzungen sind Java 21, Node.js und PostgreSQL 18 mit den Datenbanken filmlab und filmlab_test (Einrichtung siehe [backend/README.md](backend/README.md)). Das Backend lauscht auf Port 8080 und das Frontend auf http://localhost:5173. Der Entwicklungsserver des Frontends leitet Anfragen an `/api` an das Backend weiter, deshalb muss das Backend dafür laufen.

| Bereich | Start (im jeweiligen Ordner) | Tests |
|---|---|---|
| Backend (Ordner backend) | `./mvnw spring-boot:run` | `./mvnw test` |
| Frontend (Ordner frontend) | `npm install` einmalig, dann `npm run dev` | `npm test` |

## Als Container starten

Das Dockerfile im Hauptordner baut Oberfläche und Backend zu einem Image. Der Bau läuft in drei Stufen. Stufe 1 baut die Oberfläche mit Node. Stufe 2 baut das Backend mit Maven und legt die Oberfläche in den Ordner static. Stufe 3 enthält nur Java 21 und die JAR-Datei. Spring Boot liefert dann Oberfläche und Schnittstelle unter einer Adresse aus. Die Tests laufen nicht beim Bau des Images, weil sie eine Datenbank brauchen. Sie laufen in der Pipeline.

Die Datenbank gehört nicht ins Image. Ihr Zugang kommt beim Start über die Umgebungsvariablen DATABASE_URL, DATABASE_USER und DATABASE_PASSWORD. Voraussetzung ist ein laufendes Docker Desktop.

```
docker build -t filmlab .
docker run --rm -p 8080:8080 -e DATABASE_URL=jdbc:postgresql://host.docker.internal:5432/filmlab -e DATABASE_USER=$(whoami) filmlab
```

Danach ist die Anwendung unter http://localhost:8080 erreichbar. Der Name host.docker.internal steht im Container für den Rechner, auf dem PostgreSQL läuft. Die lokale Datenbankrolle heißt wie der Benutzer des Rechners, deshalb setzt `$(whoami)` den Benutzernamen. Ein lokal gestartetes Backend ist vorher zu beenden, weil es denselben Port 8080 belegt.

## Pipeline

Die Pipeline liegt in `.github/workflows/ci.yml` und läuft mit GitHub Actions bei jedem Pull Request nach `main` und bei jedem Push auf `main`. Der Job Frontend startet auf einem frischen Linux-Rechner mit Node.js 26, der Version des Dockerfiles. Er prüft, ob sich die Pakete installieren lassen (`npm ci`), der Quelltext die Lint-Prüfung besteht (`npm run lint`), die Tests grün sind (`npm test`) und sich die Oberfläche bauen lässt (`npm run build`). Das Ergebnis erscheint als Haken oder Kreuz im Pull Request. Der Job Backend läuft gleichzeitig. Neben dem Job startet GitHub einen PostgreSQL-18-Container mit der leeren Datenbank filmlab_test, und der Job baut das Backend mit Java 21 und führt dabei alle Backend-Tests aus (`./mvnw package`). Der Datenbank-Container braucht kein Passwort, weil er nur innerhalb des Jobs erreichbar ist und danach verschwindet.

## Betrieb

FilmLab läuft auf zwei Diensten. Render betreibt die Anwendung als Web Service, Neon betreibt die Datenbank. Beide liegen in der Region Frankfurt und nutzen den kostenlosen Tarif. Render stellt die Seite über HTTPS bereit. Die öffentliche Adresse steht bewusst nicht in diesem Repository, weil die Anwendung keine Anmeldung hat. Wer die Adresse kennt, könnte Rezepte anlegen und löschen.

| Dienst | Aufgabe | Einstellungen |
|---|---|---|
| Render | Baut das Image aus dem Dockerfile und führt es aus | Web Service mit Docker, Branch main, Region Frankfurt, Tarif Free, Health Check Path `/api/health` |
| Neon | Betreibt die PostgreSQL-Datenbank | Projekt filmlab, PostgreSQL 18, Region Frankfurt, Datenbank neondb, direkte Verbindung ohne Connection Pooling |

### Veröffentlichung

Änderungen gelangen nur über einen Pull Request nach `main` in den Betrieb. Nach dem Merge läuft die Pipeline auch auf `main`. Render nutzt für das Auto-Deploy die Einstellung After CI Checks Pass und startet einen neuen Deploy erst, wenn alle Checks aus GitHub Actions bestanden sind. Schlägt ein Check fehl, findet kein Deploy statt. Render baut das Image selbst aus dem Dockerfile im Repository. Beim Start der Anwendung legt Flyway fehlende Tabellen an und führt neue Migrationen in der Neon-Datenbank aus.

### Umgebungsvariablen

Die Anwendung liest ihre Konfiguration aus Umgebungsvariablen. Die Werte sind bei Render gesetzt und stehen nicht im Repository.

| Variable | Bedeutung |
|---|---|
| `PORT` | Teilt Render mit, auf welchem Port die Anwendung lauscht. Render erwartet sonst Port 10000, Spring Boot nutzt standardmäßig 8080. |
| `JAVA_TOOL_OPTIONS` | Begrenzt den Java-Heap mit `-XX:MaxRAMPercentage=50` auf die Hälfte des Speichers, weil der Free-Tarif nur 512 MB RAM bietet. |
| `DATABASE_URL` | JDBC-Adresse der Neon-Datenbank in der Form `jdbc:postgresql://HOST/DATENBANK?sslmode=require`, ohne Benutzer und Passwort. |
| `DATABASE_USER` | Datenbankrolle bei Neon. |
| `DATABASE_PASSWORD` | Passwort dieser Rolle. |

### Einrichtung

Bei Neon wird ein Projekt in der Region AWS Europe Central 1 (Frankfurt) mit PostgreSQL 18 angelegt. Die Region lässt sich danach nicht mehr ändern. Im Dialog Connect wird Connection Pooling ausgeschaltet, weil Flyway eine direkte Verbindung braucht. Dort stehen auch Host, Datenbankname, Rolle und Passwort.

Bei Render wird ein neuer Web Service aus dem GitHub-Repository angelegt, mit der Sprache Docker, dem Branch main, der Region Frankfurt und dem Tarif Free. Danach werden die fünf Variablen eingetragen. Der Health Check Path ist `/api/health` und das Auto-Deploy steht auf After CI Checks Pass.

### Eigenschaften des kostenlosen Tarifs

Render fährt die Anwendung nach 15 Minuten ohne Anfrage herunter. Der erste Aufruf danach dauerte nach zwei Wochen Pause etwa anderthalb Minuten, weil Java mit 0,1 CPU erst starten muss. Neon legt die Datenbank bei Inaktivität schlafen und weckt sie beim nächsten Zugriff automatisch. Die Daten bleiben dabei erhalten, denn sie liegen dauerhaft in der Datenbank. Das Dateisystem des Containers wird bei jedem Neustart geleert, deshalb speichert die Anwendung keine Daten im Dateisystem.

## Dokumentation

| Dokument | Inhalt |
|---|---|
| [docs/wireframes](docs/wireframes/README.md) | Wireframes aller Screens für Handy und Desktop |
| [docs/diagramme](docs/diagramme/README.md) | C4-Diagramme für Kontext und Container mit den Architekturentscheidungen |
| [docs/projektstrukturplan.md](docs/projektstrukturplan.md) | Projektstrukturplan mit Arbeitspaketen und Zuordnung zu den Tickets |
| [docs/risikoanalyse.md](docs/risikoanalyse.md) | Risiken mit Bewertung und Gegenmaßnahmen |
| [docs/stakeholder.md](docs/stakeholder.md) | Stakeholder-Übersicht |
| [docs/definition-of-done.md](docs/definition-of-done.md) | Kriterien, wann ein Ticket als erledigt gilt |

## Vorgehen

Die Arbeit folgt einem Kanban-Vorgehen mit [GitHub Projects](https://github.com/users/theseppl/projects/1). Die Anforderungen liegen als Tickets vor und tragen eine Priorität (Muss, Soll, Kann). Wann ein Ticket als erledigt gilt, steht in [docs/definition-of-done.md](docs/definition-of-done.md).

## Hinweise

Das Repository enthält keine Zugangsdaten. Konfigurationswerte wie Datenbankzugang oder Passwörter werden über Umgebungsvariablen gesetzt. Kursmaterial der IU ist nicht Teil des Repositorys.
