# Architekturdiagramme

Die Diagramme beschreiben die Architektur von FilmLab nach dem C4-Modell auf den Ebenen Kontext und Container. Sie sind selbst erstellt mit Lucidchart (Eigene Darstellung, Notation nach c4model.com) und liegen im Stand vom 12.12.2026 vor. Das Komponentendiagramm des Backends folgt in Iteration 3.

## Kontext

![C4 Kontextdiagramm von FilmLab](c4-kontext.png)

Der Filmentwickler nutzt FilmLab im Browser auf Handy oder Rechner und liefert eigene Rezepte und Protokolle. Die Fachdaten der Hersteller wurden einmalig aus Datenblättern übernommen. Zur Laufzeit gibt es keine Schnittstelle zu fremden Systemen.

## Container

![C4 Containerdiagramm von FilmLab](c4-container.png)

| Container | Technik | Aufgabe |
|---|---|---|
| Single-Page-Anwendung | React, TypeScript, Vite | Läuft im Browser des Geräts und enthält Oberfläche, Timer, Signale und den Ablaufzustand |
| Spring-Boot-Anwendung | Java 21, Spring Boot 3, Docker auf Render | Stellt die REST-Schnittstelle und die Fachlogik bereit, liefert die gebaute Oberfläche aus und führt beim Start die Flyway-Migrationen aus |
| PostgreSQL-Datenbank | PostgreSQL bei Neon | Speichert Rezepte, Fachdaten und Protokolle |

## Entscheidungen

- Die Fachlogik liegt im Backend. Ansatzmengen, Entwicklungszeit und Warnungen werden dort berechnet und sind mit JUnit ohne Framework testbar. Die Berechnung braucht dafür eine Verbindung zum Server.
- Der laufende Ablauf liegt im Browser-Speicher des Geräts und nicht in der Datenbank. Der Dienst bei Render schläft nach 15 Minuten ohne Zugriff ein, ein Ablauf soll davon nicht abhängen. Erst das Protokoll geht am Ende zum Server.
- Backend und Oberfläche bilden einen Container. Die Spring-Boot-Anwendung liefert die gebaute Oberfläche selbst aus.

Nicht dargestellt sind die Anmeldung und der Offlinebetrieb, die beide als Soll-Anforderungen geführt werden.
