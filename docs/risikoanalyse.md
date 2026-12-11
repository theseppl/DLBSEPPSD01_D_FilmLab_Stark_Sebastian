# Risikoanalyse

Stand 11.12.2026, Entwurf. Die Risiken sind aufgelistet, bewertet und mit Gegenmaßnahmen versehen. Wahrscheinlichkeit und Auswirkung werden je mit 1 (gering), 2 (mittel) oder 3 (hoch) bewertet. Der Wert ist das Produkt aus beiden. Werte von 1 bis 2 gelten als gering, 3 bis 4 als mittel und 6 bis 9 als hoch. Die Bewertung ist eine Einschätzung ohne Erfahrungswerte aus früheren Projekten. Sie wird beim wöchentlichen Abgleich von Plan und tatsächlichen Stunden überprüft.

## Offene Risiken

| Nr | Risiko | Wahrscheinlichkeit | Auswirkung | Wert | Gegenmaßnahme |
|---|---|---|---|---|---|
| R-01 | Die geplanten Stunden reichen nicht, weil die Schätzungen ohne Erfahrungswerte entstanden sind. | mittel | hoch | 6 | 14 Stunden Puffer im Plan, wöchentlicher Abgleich von Plan und tatsächlichen Stunden. Bei Zeitnot gilt die Kürzungsreihenfolge, zuerst entfallen F-09 und F-27, danach der Playwright-Test. |
| R-02 | Abgabetermin und Prüfungsfenster in Bongo liegen früher als das geplante Projektende am 31.01.2027. | mittel | hoch | 6 | Termin im Kurs nachsehen, bei Bedarf den Iterationsplan anpassen und die Kürzungsreihenfolge anwenden. |
| R-03 | Aufnahme oder Upload in Bongo scheitern, und es ist nur eine Aufnahme zulässig. | mittel | hoch | 6 | Den Anwendungstest mehrfach zum Üben nutzen, die Zeit von 15 Minuten proben, den Browser nach der Anleitung einrichten und für Upload und Verarbeitung 30 bis 45 Minuten Reserve lassen. |
| R-04 | Wake Lock, Ton und Vibration verhalten sich im mobilen Safari anders als erwartet. | hoch | mittel | 6 | Früh auf einem echten Gerät testen, sobald die erste Version unter HTTPS läuft (Iteration 1). Alle Signale hörbar und sichtbar auslegen (N-11), der Ton wird durch die erste Nutzerinteraktion freigeschaltet. |
| R-05 | Der Cold Start bei Render stört die Vorführung. Der Dienst schläft nach 15 Minuten ein, das Aufwachen dauert rund eine Minute. | hoch | mittel | 6 | Demo-Video als Grundlage der Vorführung, die Seite vor der Aufnahme wecken (N-14). |
| R-06 | Die Zeitanzeige weicht ab, wenn der Browser Hintergrund-Tabs drosselt oder der Bildschirm gesperrt wird. | mittel | hoch | 6 | Den Endzeitpunkt speichern und die Restzeit daraus berechnen (F-16, F-23). Die Zeitberechnung wird durch Unit-Tests abgesichert (N-10). |
| R-07 | Fachwerte aus den Datenblättern sind falsch, unvollständig oder nur abgeleitet. | mittel | hoch | 6 | Quelle und Status je Wert anzeigen (N-13), Herstellerangaben vorrangig verwenden, Annahmen kennzeichnen und bei Grenzwerten warnen (F-14). |
| R-08 | Die kostenlosen Tarife von Render oder Neon ändern sich oder fallen weg. | mittel | mittel | 4 | Die Anwendung als Docker-Image lauffähig halten und die Datenbank über Flyway neu aufbauen können. Das Demo-Video dient als Nachweis. |
| R-09 | Das Gerüst mit Render, Neon, Flyway und Pipeline braucht in Iteration 1 mehr Zeit als geplant. | mittel | mittel | 4 | Zuerst den kleinsten lauffähigen Schnitt bauen und den Puffer der Folgewochen nutzen. |
| R-10 | Der Projektautor fällt durch beruflichen oder privaten Aufwand zeitweise aus. | mittel | mittel | 4 | Puffer im Plan, Meilensteine jeweils zum Wochenende und frühe Umsetzung der Muss-Anforderungen. |
| R-11 | Code oder Unterlagen gehen durch einen Defekt am Rechner verloren. | gering | hoch | 3 | Code regelmäßig nach GitHub übertragen und den Projektordner zusätzlich sichern. |
| R-12 | Zugangsdaten, Kursmaterial oder personenbezogene Daten landen im öffentlichen Repository. | gering | hoch | 3 | Die Datei .gitignore schließt sie aus, Konfigurationswerte kommen aus Umgebungsvariablen, vor jedem Push folgt eine Kontrolle (N-06). |

## Geschlossene Risiken

| Risiko | Stand |
|---|---|
| Das Konzept wird nicht oder verspätet vom Tutor freigegeben. | Weggefallen. Der Tutor hat das Projekt am 11.12.2026 freigegeben. |
