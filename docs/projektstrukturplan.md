# Projektstrukturplan

Stand 11.12.2026, Entwurf. Der Projektstrukturplan gliedert die Arbeit an FilmLab in zehn Teilbereiche mit ihren Arbeitspaketen. Die Teilbereiche folgen der Gliederung der Anforderungen. Die Ticketnummern verweisen auf das Kanban-Board, die Iterationen auf den Iterationsplan.

## Übersicht

```mermaid
flowchart LR
  P["FilmLab"]
  P --> A1["1 Projektmanagement"]
  A1 --> B1_1["1.1 Repository und Board einrichten"]
  A1 --> B1_2["1.2 Projektstrukturplan, Risikoanalyse und Stakeholder-Übersicht"]
  A1 --> B1_3["1.3 Definition of Done festlegen"]
  A1 --> B1_4["1.4 Stunden und Fortschritt wöchentlich abgleichen"]
  P --> A2["2 Konzept und Architektur"]
  A2 --> B2_1["2.1 Wireframes"]
  A2 --> B2_2["2.2 C4-Diagramme für Kontext und Container"]
  A2 --> B2_3["2.3 C4-Komponentendiagramm"]
  A2 --> B2_4["2.4 Klassen- und Sequenzdiagramm"]
  P --> A3["3 Gerüst und Betrieb"]
  A3 --> B3_1["3.1 React-Frontend und Spring-Boot-Backend als Gerüst"]
  A3 --> B3_2["3.2 Datenbank mit Flyway, Daten auf dem Server"]
  A3 --> B3_3["3.3 Build und Tests mit GitHub Actions"]
  A3 --> B3_4["3.4 Betrieb auf Render und Neon mit HTTPS"]
  P --> A4["4 Rezepte"]
  A4 --> B4_1["4.1 Fachdaten in der Datenbank"]
  A4 --> B4_2["4.2 Rezeptliste mit Suche und Filter"]
  A4 --> B4_3["4.3 Rezeptdetail"]
  A4 --> B4_4["4.4 Rezepte anlegen, bearbeiten, prüfen und löschen"]
  P --> A5["5 Ansatz"]
  A5 --> B5_1["5.1 Checkliste"]
  A5 --> B5_2["5.2 Tankvolumen und Ansatzmengen"]
  A5 --> B5_3["5.3 Entwicklungszeit und Warnungen"]
  P --> A6["6 Ablauf"]
  A6 --> B6_1["6.1 Ablaufschritte, Fortschritt, Weiterschalten und Abbrechen"]
  A6 --> B6_2["6.2 Timer und Signale"]
  A6 --> B6_3["6.3 Zählschritte und Trocknen"]
  A6 --> B6_4["6.4 Bildschirm eingeschaltet lassen und Ablauf nach Neuladen fortsetzen"]
  P --> A7["7 Protokoll"]
  A7 --> B7_1["7.1 Protokoll speichern und verwerfen"]
  A7 --> B7_2["7.2 Protokollliste"]
  A7 --> B7_3["7.3 Protokoll bearbeiten und löschen, optionale Felder"]
  P --> A8["8 Oberfläche und Plattform"]
  A8 --> B8_1["8.1 Oberfläche für Handy und Rechner"]
  A8 --> B8_2["8.2 Große Tasten im Ablauf"]
  A8 --> B8_3["8.3 Einfache Anmeldung (Soll)"]
  A8 --> B8_4["8.4 Ablauf ohne Netzverbindung (Soll)"]
  P --> A9["9 Qualitätssicherung"]
  A9 --> B9_1["9.1 Unit-, Komponenten- und Integrationstests"]
  A9 --> B9_2["9.2 Durchlauftests in Frontend und Backend"]
  A9 --> B9_3["9.3 End-to-End-Test mit Playwright"]
  P --> A10["10 Dokumentation und Abgabe"]
  A10 --> B10_1["10.1 Code- und Backend-Dokumentation"]
  A10 --> B10_2["10.2 Folienentwurf"]
  A10 --> B10_3["10.3 Demo-Video und Demonstration ohne Cold Start"]
  A10 --> B10_4["10.4 Präsentation fertigstellen"]
  A10 --> B10_5["10.5 Reflexion"]
  A10 --> B10_6["10.6 Anwendungstest und Aufnahme in Bongo"]
  A10 --> B10_7["10.7 Abnahme des Repositories mit Link auf der Titelfolie, ohne Zugangsdaten"]
```

## Arbeitspakete

| Nr | Arbeitspaket | Tickets | Iteration |
|---|---|---|---|
| **1** | **Projektmanagement** | | |
| 1.1 | Repository und Board einrichten | keine | 0 |
| 1.2 | Projektstrukturplan, Risikoanalyse und Stakeholder-Übersicht | D-01, D-02, D-03 | 0 |
| 1.3 | Definition of Done festlegen | D-04 | 0 |
| 1.4 | Stunden und Fortschritt wöchentlich abgleichen | laufend | 0 bis 7 |
| **2** | **Konzept und Architektur** | | |
| 2.1 | Wireframes | bereits abgeschlossen | vor Projektstart |
| 2.2 | C4-Diagramme für Kontext und Container | D-05 | 1 |
| 2.3 | C4-Komponentendiagramm | D-06 | 3 |
| 2.4 | Klassen- und Sequenzdiagramm | D-07 | 6 |
| **3** | **Gerüst und Betrieb** | | |
| 3.1 | React-Frontend und Spring-Boot-Backend als Gerüst | N-01, N-02 | 1 |
| 3.2 | Datenbank mit Flyway, Daten auf dem Server | N-08, F-31 | 1 |
| 3.3 | Build und Tests mit GitHub Actions | N-09 | 1 |
| 3.4 | Betrieb auf Render und Neon mit HTTPS | N-07 | 1 |
| **4** | **Rezepte** | | |
| 4.1 | Fachdaten in der Datenbank | F-29, N-13 | 2 |
| 4.2 | Rezeptliste mit Suche und Filter | F-01, F-02, F-03, F-34 | 2 |
| 4.3 | Rezeptdetail | F-04 | 2 |
| 4.4 | Rezepte anlegen, bearbeiten, prüfen und löschen | F-05 bis F-09 | 2 |
| **5** | **Ansatz** | | |
| 5.1 | Checkliste | F-10 | 3 |
| 5.2 | Tankvolumen und Ansatzmengen | F-11, F-12 | 3 |
| 5.3 | Entwicklungszeit und Warnungen | F-13, F-14 | 3 |
| **6** | **Ablauf** | | |
| 6.1 | Ablaufschritte, Fortschritt, Weiterschalten und Abbrechen | F-15, F-21 | 4 |
| 6.2 | Timer und Signale | F-16, F-17, F-18, N-10, N-11 | 4 |
| 6.3 | Zählschritte und Trocknen | F-19, F-20 | 5 |
| 6.4 | Bildschirm eingeschaltet lassen und Ablauf nach Neuladen fortsetzen | F-22, F-23 | 5 |
| **7** | **Protokoll** | | |
| 7.1 | Protokoll speichern und verwerfen | F-24, F-25 | 5 |
| 7.2 | Protokollliste | F-26 | 5 |
| 7.3 | Protokoll bearbeiten und löschen, optionale Felder | F-27, F-28 | 5 |
| **8** | **Oberfläche und Plattform** | | |
| 8.1 | Oberfläche für Handy und Rechner | F-30 | 6 |
| 8.2 | Große Tasten im Ablauf | N-12 | 6 |
| 8.3 | Einfache Anmeldung (Soll) | F-32 | nicht eingeplant |
| 8.4 | Ablauf ohne Netzverbindung (Soll) | F-33 | nicht eingeplant |
| **9** | **Qualitätssicherung** | | |
| 9.1 | Unit-, Komponenten- und Integrationstests | N-03 | laufend |
| 9.2 | Durchlauftests in Frontend und Backend | N-03 | 6 |
| 9.3 | End-to-End-Test mit Playwright | N-03 | 7 |
| **10** | **Dokumentation und Abgabe** | | |
| 10.1 | Code- und Backend-Dokumentation | N-04 | 6 |
| 10.2 | Folienentwurf | D-08 | 6 |
| 10.3 | Demo-Video und Demonstration ohne Cold Start | D-09, N-14 | 7 |
| 10.4 | Präsentation fertigstellen | D-10 | 7 |
| 10.5 | Reflexion | D-11 | 7 |
| 10.6 | Anwendungstest und Aufnahme in Bongo | D-12 | 7 |
| 10.7 | Abnahme des Repositories mit Link auf der Titelfolie, ohne Zugangsdaten | N-05, N-06 | 7 |

Die Zeilen mit der Iteration "laufend" begleiten das ganze Projekt. Die Arbeitspakete 8.3 und 8.4 sind Soll-Anforderungen und im Iterationsplan nicht eingeplant. Sie kommen nur dazu, wenn der Puffer reicht. Das Arbeitspaket 2.1 (Wireframes) war vor dem Projektstart abgeschlossen und hat deshalb kein Ticket. Das Arbeitspaket 1.1 (Repository und Board) hat kein eigenes Ticket, die Tickets N-05 und N-06 sind Abnahmekriterien und gehören zum Arbeitspaket 10.7.
