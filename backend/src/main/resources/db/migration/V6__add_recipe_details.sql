-- Sechste Migration. Sie ergänzt am Rezept, was die Detailansicht anzeigt.
-- Erstens den Fixierer mit seiner Fixierzeit.
-- Zweitens einen eigenen Status für Werte, die nicht aus derselben Quelle stammen wie die Entwicklungszeit.
-- Bisher stand das nur als Text in der Spalte note.

-- Fixierer und Fixierzeit. Sind die Felder leer, gilt der Fixierschritt des eigenen Standardablaufs (PS-ADOX-3).
ALTER TABLE recipe ADD COLUMN fixer_dilution_id VARCHAR(30) REFERENCES dilution (id);
ALTER TABLE recipe ADD COLUMN fix_minutes NUMERIC(5, 2);

-- Status des Belichtungsindex. Leer heißt, es gelten Status und Quelle des Rezepts.
ALTER TABLE recipe ADD COLUMN ei_status VARCHAR(30)
    CHECK (ei_status IN ('Herstellerangabe', 'aus Diagramm abgelesen', 'abgeleitet', 'eigene Angabe', 'Annahme', 'offen'));

-- Status und Quelle des Temperaturfaktors k.
ALTER TABLE recipe ADD COLUMN temperature_factor_status VARCHAR(30)
    CHECK (temperature_factor_status IN ('Herstellerangabe', 'aus Diagramm abgelesen', 'abgeleitet', 'eigene Angabe', 'Annahme', 'offen'));
ALTER TABLE recipe ADD COLUMN temperature_factor_source_id VARCHAR(10) REFERENCES source (id);

-- Die Rodinal-Anleitung (Q03) nennt keine Empfindlichkeit. Diese Werte sind angenommen.
UPDATE recipe SET ei_status = 'Annahme' WHERE source_id = 'Q03' AND ei IS NOT NULL;

-- Der Faktor k ist eine Annahme. Als Grundlage dienten die Kodak-Werte aus Q01, wie in der Regel RG-TEMP-MODELL.
UPDATE recipe SET temperature_factor_status = 'Annahme', temperature_factor_source_id = 'Q01'
WHERE temperature_factor IS NOT NULL;

-- Das eigene Rezept bekommt den Fixierer aus der eigenen Praxis.
UPDATE recipe SET fixer_dilution_id = 'V-ADOFIX-1+5', fix_minutes = 3.00
WHERE code = 'R-TRIX400-ADONAL-1+25-EIGEN';

-- Anzeigenamen der Fixierer.
UPDATE dilution SET display_name = 'Adofix Plus ' || label WHERE chemical_id = 'C-ADOFIX-PLUS';
