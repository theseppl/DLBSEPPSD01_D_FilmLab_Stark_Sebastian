# Definition of Done

Ein Ticket gilt als erledigt, wenn alle folgenden Punkte erfüllt sind. Die Liste ist ein Entwurf und wird in Iteration 0 gemeinsam festgelegt.

## Tickets mit Code

1. Die Anforderung ist so umgesetzt, wie sie im Ticket beschrieben ist.
2. Für die im Ticket genannte Teststufe gibt es automatisierte Tests, und sie laufen lokal erfolgreich.
3. Der Build in GitHub Actions ist grün (sobald die Pipeline besteht, geplant für Iteration 1).
4. Die Änderung liegt auf einem eigenen Branch mit Bezug zum Ticket und wird per Pull Request in main übernommen. Die Commit-Nachrichten nennen die Ticketnummer.
5. Die Funktion wurde einmal von Hand im Browser ausprobiert, in der Handyansicht und am Rechner.
6. Im Code und in der Git-Historie stehen keine Zugangsdaten, Tokens oder Passwörter.
7. Betroffene Dokumentation ist angepasst, zum Beispiel README, Diagramme oder Konzept.
8. Das Ticket steht im Board in der Spalte Erledigt.

## Tickets ohne Code

Bei Tickets zu Diagrammen, Konzept oder Planung gilt statt der Punkte 2 bis 5 Folgendes. Das Ergebnis liegt im Ordner docs, ist vollständig und stimmt mit dem Stand der Umsetzung überein. Die Punkte 6 bis 8 gelten unverändert.
