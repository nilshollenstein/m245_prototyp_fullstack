-- Testdaten, damit alle mit denselben Daten starten.
-- Passwort aller Testbenutzer: test1234 (BCrypt, passt zu Spring Security)

CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO benutzer (email, passwort_hash, vorname, nachname) VALUES
    ('anna@example.com', crypt('test1234', gen_salt('bf', 10)), 'Anna', 'Muster'),
    ('ben@example.com',  crypt('test1234', gen_salt('bf', 10)), 'Ben',  'Beispiel');

INSERT INTO parkplatz (besitzer_id, strasse, hausnummer, plz, ort, platznummer, preis_pro_stunde, beschreibung) VALUES
    (1, 'Bahnhofstrasse', '5',  '8001', 'Zürich', '12', 3.00, 'Tiefgarage, 2. UG'),
    (1, 'Seestrasse',     '20', '8002', 'Zürich', NULL, 2.50, 'Aussenparkplatz vor dem Haus');

INSERT INTO buchung (parkplatz_id, mieter_id, start_zeit, end_zeit, gesamtpreis) VALUES
    (1, 2, '2026-12-16 08:00', '2026-12-16 12:00', 12.00);
