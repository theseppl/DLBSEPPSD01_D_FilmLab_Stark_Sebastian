-- Achte Migration. Sie gibt Entwicklern und Fixierern einen Kurznamen.
-- Er steht in den Auswahllisten des Formulars und im Anzeigenamen neuer Verdünnungen, zum Beispiel "D-76 1+3".

ALTER TABLE chemical ADD COLUMN short_name VARCHAR(40);

UPDATE chemical SET short_name = 'Adonal'       WHERE id = 'C-ADONAL';
UPDATE chemical SET short_name = 'Adofix Plus'  WHERE id = 'C-ADOFIX-PLUS';
UPDATE chemical SET short_name = 'T-MAX'        WHERE id = 'C-KODAK-TMAX';
UPDATE chemical SET short_name = 'T-MAX RS'     WHERE id = 'C-KODAK-TMAXRS';
UPDATE chemical SET short_name = 'HC-110'       WHERE id = 'C-KODAK-HC110';
UPDATE chemical SET short_name = 'D-76'         WHERE id = 'C-KODAK-D76';
UPDATE chemical SET short_name = 'XTOL'         WHERE id = 'C-KODAK-XTOL';
UPDATE chemical SET short_name = 'MICRODOL-X'   WHERE id = 'C-KODAK-MICRODOLX';
UPDATE chemical SET short_name = 'MAX Fixierbad' WHERE id = 'C-KODAK-MAXFIX';
