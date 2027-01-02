-- Vierte Migration. Sie ersetzt die einfache Rezepttabelle aus V1 durch die Tabelle der Fachdaten
-- und legt die Entwicklungszeiten je Temperatur an. V1 bis V3 bleiben unverändert.

-- Die alte Tabelle enthielt nur Testeinträge mit einem Namen.
DROP TABLE recipe;

-- Ein Rezept verbindet Film, Entwickler in einer Verdünnung und Kippschema mit einer Entwicklungszeit.
-- Die Nummer in id vergibt die Datenbank.
-- code ist das Kürzel aus der Mappe und bleibt bei selbst angelegten Rezepten leer.
CREATE TABLE recipe (
    id                  BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code                VARCHAR(50)  UNIQUE,
    film_id             VARCHAR(20)  NOT NULL REFERENCES film (id),
    dilution_id         VARCHAR(30)  NOT NULL REFERENCES dilution (id),
    agitation_scheme_id VARCHAR(20)  NOT NULL REFERENCES agitation_scheme (id),
    ei                  INTEGER,
    push_stops          INTEGER      NOT NULL DEFAULT 0,
    processing          VARCHAR(40)  NOT NULL,
    contrast            VARCHAR(100),
    time_20c_minutes    NUMERIC(5, 2),
    temperature_factor  NUMERIC(4, 2),
    source_id           VARCHAR(10)  NOT NULL REFERENCES source (id),
    citation            VARCHAR(100),
    status              VARCHAR(30)  NOT NULL
        CHECK (status IN ('Herstellerangabe', 'aus Diagramm abgelesen', 'abgeleitet', 'eigene Angabe', 'Annahme', 'offen')),
    note                TEXT
);

-- Entwicklungszeiten eines Rezepts bei verschiedenen Temperaturen.
-- time_minutes bleibt leer, wenn die Quelle keine Zeit nennt. kind sagt, um welche Art von Wert es sich handelt.
-- ON DELETE CASCADE heißt, mit einem Rezept verschwinden auch seine Zeitpunkte.
CREATE TABLE time_temperature (
    id            BIGINT        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipe_id     BIGINT        NOT NULL REFERENCES recipe (id) ON DELETE CASCADE,
    temperature_f NUMERIC(5, 1),
    temperature_c NUMERIC(5, 1) NOT NULL,
    time_minutes  NUMERIC(5, 2),
    kind          VARCHAR(40)   NOT NULL,
    source_id     VARCHAR(10)   NOT NULL REFERENCES source (id),
    note          TEXT,
    UNIQUE (recipe_id, temperature_c)
);

-- Anzeigename der Entwickler in der Rezeptliste, zum Beispiel "Adonal 1+25".
-- Die Kodak-Bezeichnungen enthalten den Namen schon.
ALTER TABLE dilution ADD COLUMN display_name VARCHAR(60);
UPDATE dilution SET display_name = 'Adonal ' || label WHERE chemical_id = 'C-ADONAL';
UPDATE dilution SET display_name = label WHERE chemical_id LIKE 'C-KODAK-%';
