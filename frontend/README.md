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
| src/App.tsx | Startseite mit Anzeige des Backend-Status |
| src/api | Aufrufe der Backend-Schnittstelle |
| src/test | Gemeinsame Einrichtung der Tests |
| vite.config.ts | Einstellungen für Vite und Vitest, dazu die Weiterleitung von /api an das Backend auf Port 8080 |

## Anbindung an das Backend

Im Entwicklungsmodus leitet Vite Anfragen an /api an http://localhost:8080 weiter. Das Backend muss dafür laufen. Im Betrieb liefert das Backend später die gebaute Oberfläche aus, sodass beide unter derselben Adresse erreichbar sind.
