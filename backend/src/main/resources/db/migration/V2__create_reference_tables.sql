-- Zweite Migration. Sie legt die Tabellen für die Stammdaten aus der Fachdatenmappe an.
-- Die Daten selbst folgen in der Migration V3. Rezepte und Entwicklungszeiten kommen später dazu.
--
-- So liest man die Tabellen.
-- Jede Tabelle hat die Spalte id als Primärschlüssel. Als Werte dienen die Kürzel der Mappe, zum Beispiel F-TRIX400.
-- NOT NULL heißt, das Feld muss gefüllt sein.
-- REFERENCES ist ein Fremdschlüssel. Die Datenbank lehnt Verweise auf Zeilen ab, die es nicht gibt.
-- CHECK erlaubt in einer Spalte nur die genannten Werte.

-- Quellen der Fachwerte. Alle anderen Tabellen verweisen hierher.
CREATE TABLE source (
    id              VARCHAR(10)  PRIMARY KEY,
    title           VARCHAR(200) NOT NULL,
    publisher       VARCHAR(100) NOT NULL,
    document_number VARCHAR(50),
    edition         VARCHAR(30),
    language        VARCHAR(20),
    location        VARCHAR(300) NOT NULL,
    note            TEXT
);

-- Filme mit ihren Stammdaten.
CREATE TABLE film (
    id            VARCHAR(20)  PRIMARY KEY,
    manufacturer  VARCHAR(60)  NOT NULL,
    name          VARCHAR(100) NOT NULL,
    code          VARCHAR(20),
    iso           INTEGER,
    sensitization VARCHAR(40),
    formats       VARCHAR(100),
    own_stock     BOOLEAN      NOT NULL,
    source_id     VARCHAR(10)  NOT NULL REFERENCES source (id),
    status        VARCHAR(30)  NOT NULL
        CHECK (status IN ('Herstellerangabe', 'aus Diagramm abgelesen', 'abgeleitet', 'eigene Angabe', 'Annahme', 'offen')),
    note          TEXT
);

-- Entwickler, Fixierer, Netzmittel und weitere Chemie.
-- Der Hersteller darf fehlen, weil Leitungswasser keinen hat.
CREATE TABLE chemical (
    id                          VARCHAR(20)  PRIMARY KEY,
    manufacturer                VARCHAR(60),
    name                        VARCHAR(100) NOT NULL,
    kind                        VARCHAR(30)  NOT NULL,
    form                        VARCHAR(40),
    usage                       VARCHAR(40),
    shelf_life_concentrate      VARCHAR(200),
    shelf_life_working_solution VARCHAR(200),
    capacity                    VARCHAR(300),
    safety                      VARCHAR(300),
    own_stock                   BOOLEAN      NOT NULL,
    source_id                   VARCHAR(10)  NOT NULL REFERENCES source (id),
    status                      VARCHAR(30)  NOT NULL
        CHECK (status IN ('Herstellerangabe', 'aus Diagramm abgelesen', 'abgeleitet', 'eigene Angabe', 'Annahme', 'offen')),
    note                        TEXT
);

-- Mischverhältnisse je Chemikalie. Bei Fixierern gehört die Behandlungszeit in Minuten dazu.
CREATE TABLE dilution (
    id                VARCHAR(30)  PRIMARY KEY,
    chemical_id       VARCHAR(20)  NOT NULL REFERENCES chemical (id),
    label             VARCHAR(60)  NOT NULL,
    parts_concentrate NUMERIC(6, 2),
    parts_water       NUMERIC(6, 2),
    application       VARCHAR(30)  NOT NULL,
    minutes_from      NUMERIC(5, 2),
    minutes_to        NUMERIC(5, 2),
    source_id         VARCHAR(10)  NOT NULL REFERENCES source (id),
    status            VARCHAR(30)  NOT NULL
        CHECK (status IN ('Herstellerangabe', 'aus Diagramm abgelesen', 'abgeleitet', 'eigene Angabe', 'Annahme', 'offen')),
    note              TEXT
);

-- Bewegungsschemata (Kipprhythmus). Alle Dauern stehen in Sekunden.
-- Die erste Phase darf fehlen, weil nicht jede Quelle sie nennt.
CREATE TABLE agitation_scheme (
    id                      VARCHAR(20) PRIMARY KEY,
    name                    VARCHAR(80) NOT NULL,
    first_phase_seconds     INTEGER,
    first_phase_description VARCHAR(300),
    interval_seconds        INTEGER     NOT NULL,
    movement_seconds        INTEGER,
    movement_description    VARCHAR(300),
    source_id               VARCHAR(10) NOT NULL REFERENCES source (id),
    status                  VARCHAR(30) NOT NULL
        CHECK (status IN ('Herstellerangabe', 'aus Diagramm abgelesen', 'abgeleitet', 'eigene Angabe', 'Annahme', 'offen')),
    note                    TEXT
);

-- Schritte eines Ablaufs vom Entwickeln bis zum Trocknen.
-- Chemikalie und Verdünnung dürfen fehlen, zum Beispiel beim Trocknen.
CREATE TABLE process_step (
    id              VARCHAR(20) PRIMARY KEY,
    process_id      VARCHAR(30) NOT NULL,
    step_number     INTEGER     NOT NULL,
    name            VARCHAR(30) NOT NULL,
    chemical_id     VARCHAR(20) REFERENCES chemical (id),
    dilution_id     VARCHAR(30) REFERENCES dilution (id),
    minutes_from    NUMERIC(5, 2),
    minutes_to      NUMERIC(5, 2),
    duration_origin VARCHAR(60),
    agitation       VARCHAR(200),
    temperature     VARCHAR(60),
    source_id       VARCHAR(10) NOT NULL REFERENCES source (id),
    status          VARCHAR(30) NOT NULL
        CHECK (status IN ('Herstellerangabe', 'aus Diagramm abgelesen', 'abgeleitet', 'eigene Angabe', 'Annahme', 'offen')),
    note            TEXT,
    -- Jede Schrittnummer gibt es je Ablauf nur einmal.
    UNIQUE (process_id, step_number)
);

-- Fachregeln wie Grenzwerte und Hinweise. Spätere Warnungen stützen sich darauf.
CREATE TABLE domain_rule (
    id          VARCHAR(30)  PRIMARY KEY,
    area        VARCHAR(40)  NOT NULL,
    description TEXT         NOT NULL,
    value_from  NUMERIC(8, 2),
    value_to    NUMERIC(8, 2),
    unit        VARCHAR(40),
    source_id   VARCHAR(10)  NOT NULL REFERENCES source (id),
    status      VARCHAR(30)  NOT NULL
        CHECK (status IN ('Herstellerangabe', 'aus Diagramm abgelesen', 'abgeleitet', 'eigene Angabe', 'Annahme', 'offen')),
    app_note    TEXT
);
