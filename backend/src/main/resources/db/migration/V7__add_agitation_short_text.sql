-- Siebte Migration. Sie ergänzt am Kippschema eine Kurzfassung.
-- Die Detailansicht zeigt die Kurzfassung, der ausführliche Text bleibt in den vorhandenen Spalten.
ALTER TABLE agitation_scheme ADD COLUMN short_text VARCHAR(120);

UPDATE agitation_scheme SET short_text = '30 s ständig, dann alle 60 s dreimal kippen und aufklopfen' WHERE id = 'K-EIGEN-30-60';
UPDATE agitation_scheme SET short_text = '60 s ständig, dann alle 30 s bewegen' WHERE id = 'K-RODINAL-DOSE';
UPDATE agitation_scheme SET short_text = '5 s kippen, dann alle 30 s wieder 5 s' WHERE id = 'K-KODAK-DOSE';
UPDATE agitation_scheme SET short_text = 'alle 60 s 10 s kippen' WHERE id = 'K-ADOX-10-50';
