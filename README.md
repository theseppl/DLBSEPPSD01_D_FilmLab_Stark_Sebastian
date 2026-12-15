# FilmLab

Webanwendung als Assistent für die Entwicklung analoger Schwarz-Weiß-Filme. Das Projekt entsteht im Kurs Projekt Software Development (DLBSEPPSD01_D) an der IU Internationale Hochschule.

## Zweck

FilmLab begleitet Nutzerinnen und Nutzer bei der Filmentwicklung am Entwicklungstank. Die Anwendung verwaltet Rezepte, berechnet Ansatz und Entwicklungszeit in Abhängigkeit von der Temperatur, führt mit Timer und Signalen Schritt für Schritt durch den Ablauf und speichert am Ende ein Protokoll. Die Bedienung ist auf das Handy ausgelegt, die Anwendung läuft mit denselben Funktionen auch am Rechner.

## Status

Das Projekt befindet sich in Iteration 1 (Gerüst). Backend und Frontend laufen lokal, die Startseite fragt den Health-Endpunkt des Backends ab, und das Datenbankschema wird mit Flyway verwaltet. Rezepte lassen sich über die Oberfläche anlegen und werden in der Datenbank gespeichert, sodass die Daten auf dem Server liegen und unabhängig vom Gerät dieselben sind. Pipeline und Betrieb auf Render folgen in dieser Iteration. Dieser Abschnitt wird mit jeder Iteration aktualisiert.

## Technik

| Bereich | Umsetzung |
|---|---|
| Frontend | React, TypeScript, Vite, CSS Modules |
| Backend | Spring Boot 4 mit Java 21, REST-Schnittstelle |
| Datenbank | PostgreSQL (Neon), JPA, Flyway-Migrationen |
| Tests | JUnit 5, Spring Boot Test, Vitest, React Testing Library, ein End-to-End-Test mit Playwright |
| Build und Pipeline | Maven, Docker, GitHub Actions |
| Betrieb | Render |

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
