-- Testdaten, werden nur im Profil "dev" geladen (siehe application-dev.yml).
-- Passwort aller Testbenutzer: test1234 (BCrypt, passt zu Spring Security)
-- Buchungsdaten sind relativ zum aktuellen Datum, damit sie nicht veralten.

INSERT INTO benutzer (email, passwort_hash, vorname, nachname) VALUES
    ('anna@example.com', '$2a$10$zX/vPs4Oa.ai5zddD66tBO0ACuBky5DQbMRb50iDP7w9hUkpCKzxy', 'Anna', 'Muster'),
    ('ben@example.com',  '$2a$10$zX/vPs4Oa.ai5zddD66tBO0ACuBky5DQbMRb50iDP7w9hUkpCKzxy', 'Ben',  'Beispiel');

INSERT INTO parkplatz (besitzer_id, strasse, hausnummer, plz, ort, platznummer, preis_pro_stunde, beschreibung) VALUES
    ((SELECT id FROM benutzer WHERE email = 'anna@example.com'), 'Bahnhofstrasse',  '5',   '8001', 'Zürich', '12', 3.00, 'Tiefgarage, 2. UG'),
    ((SELECT id FROM benutzer WHERE email = 'anna@example.com'), 'Seestrasse',      '20',  '8002', 'Zürich', NULL, 2.50, 'Aussenparkplatz vor dem Haus'),
    ((SELECT id FROM benutzer WHERE email = 'anna@example.com'), 'Langstrasse',     '112', '8004', 'Zürich', 'B3', 2.00, 'Hinterhof, Einfahrt über die Hohlstrasse'),
    ((SELECT id FROM benutzer WHERE email = 'ben@example.com'),  'Universitätstrasse', '41', '8006', 'Zürich', '7', 4.00, 'Garage mit Ladestation'),
    ((SELECT id FROM benutzer WHERE email = 'ben@example.com'),  'Badenerstrasse',  '230', '8004', 'Zürich', NULL, 1.80, 'Carport');

-- Ben bucht Annas Platz an der Bahnhofstrasse: morgen 08:00–12:00, 4 h × 3.00 = 12.00
INSERT INTO buchung (parkplatz_id, mieter_id, start_zeit, end_zeit, gesamtpreis) VALUES
    ((SELECT id FROM parkplatz WHERE strasse = 'Bahnhofstrasse'),
     (SELECT id FROM benutzer WHERE email = 'ben@example.com'),
     CURRENT_DATE + 1 + TIME '08:00', CURRENT_DATE + 1 + TIME '12:00', 12.00);

-- Anna bucht Bens Garage: übermorgen 14:00–15:30, 1.5 h × 4.00 = 6.00
INSERT INTO buchung (parkplatz_id, mieter_id, start_zeit, end_zeit, gesamtpreis) VALUES
    ((SELECT id FROM parkplatz WHERE strasse = 'Universitätstrasse'),
     (SELECT id FROM benutzer WHERE email = 'anna@example.com'),
     CURRENT_DATE + 2 + TIME '14:00', CURRENT_DATE + 2 + TIME '15:30', 6.00);
