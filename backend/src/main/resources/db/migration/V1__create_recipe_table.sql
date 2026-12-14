-- Erste Migration. Sie legt die Tabelle für Rezepte an.
-- Flyway führt jede Datei genau einmal aus und merkt sich das in der Tabelle flyway_schema_history.
-- Eine ausgeführte Migration wird nie mehr geändert. Änderungen kommen als neue Datei mit der nächsten Versionsnummer.
CREATE TABLE recipe (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name       VARCHAR(200) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);
