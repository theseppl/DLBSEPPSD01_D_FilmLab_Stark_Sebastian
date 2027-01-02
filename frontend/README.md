# FilmLab Frontend

Single Page Application mit React, TypeScript und Vite. Die Oberfläche läuft im Browser und spricht über die REST-Schnittstelle mit dem Backend.

## Befehle

| Befehl | Wirkung |
|---|---|
| `npm install` | Lädt die Bibliotheken in den Ordner node_modules |
| `npm run dev` | Startet den Entwicklungsserver auf http://localhost:5173 |
| `npm test` | Führt die Tests mit Vitest aus |
| `npm run build` | Prüft die Typen und baut die fertigen Dateien in den Ordner dist |
| `npm run lint` | Prüft den Code mit Oxlint |

## Aufbau

| Pfad | Inhalt |
|---|---|
| src/main.tsx | Startpunkt, hängt die Anwendung in index.html ein |
| src/App.tsx | Wechselt zwischen Rezeptliste, Detailansicht, Formular und Protokollen |
| src/BottomNav.tsx | Fußleiste mit den Bereichen Rezepte und Protokoll |
| src/ProtocolView.tsx | Platzhalter für die Protokolle |
| src/Recipes.tsx | Liste der Rezepte mit Film, Entwickler, Temperatur, Zeit und Herkunft, dazu Suchfeld, Filterknöpfe und Knopf zum Aufklappen der ganzen Liste |
| src/RecipeDetailView.tsx | Detailansicht eines Rezepts nach Wireframe 2, bei eigenen Rezepten mit Löschen nach Sicherheitsfrage |
| src/RecipeForm.tsx | Formular zum Anlegen eines Rezepts nach Wireframe 2b, zeigt die Meldungen des Backends am jeweiligen Feld |
| src/formatTime.ts | Schreibweise der Zeiten in Minuten und Sekunden |
| src/filterRecipes.ts | Regeln für Suche und Filter als eigene Funktion, mit Unit-Tests in filterRecipes.test.ts |
| src/api | Aufrufe der Backend-Schnittstelle (recipes.ts für die Rezepte) |
| src/test | Gemeinsame Einrichtung der Tests |
| vite.config.ts | Einstellungen für Vite und Vitest, dazu die Weiterleitung von /api an das Backend auf Port 8080 |

## Navigation

Die Oberfläche nutzt React Router mit dem HashRouter. Die Ansicht steht hinter dem Zeichen # in der Adresse, ein Rezept zum Beispiel unter `/#/rezepte/5`. Damit funktionieren die Zurück-Taste und das Neuladen der Seite, ohne dass der Server die Adressen kennen muss. Die Liste wird beim Öffnen eines Rezepts oder der Protokolle nur ausgeblendet. Suchtext, Filter und Scrollposition bleiben so erhalten.

## Anbindung an das Backend

Im Entwicklungsmodus leitet Vite Anfragen an /api an http://localhost:8080 weiter. Das Backend muss dafür laufen. Für die Rezepte braucht es außerdem die Datenbank, die Einrichtung steht in [../backend/README.md](../backend/README.md). Die Oberfläche nutzt `GET /api/recipes` für die Liste und `GET /api/recipes/{id}` für die Detailansicht. Das Formular holt seine Auswahllisten über `GET /api/recipes/options` und speichert mit `POST /api/recipes`. Gelöscht wird mit `DELETE /api/recipes/{id}`. Die Eingaben prüft allein das Backend, damit die Regeln an einer Stelle stehen. Reihenfolge und Herkunft der Rezepte bestimmt das Backend. Suche und Filter arbeiten im Browser auf der geladenen Liste, dafür ist keine weitere Anfrage nötig. Die Entwicklungszeit kommt in Sekunden an und wird im Browser als Minuten und Sekunden angezeigt. Im Betrieb liefert das Backend die gebaute Oberfläche aus, sodass beide unter derselben Adresse erreichbar sind.
