-- Beschleunigt die Prüfung auf überschneidende Buchungen eines Parkplatzes
CREATE INDEX idx_buchung_parkplatz_zeitraum ON buchung (parkplatz_id, start_zeit, end_zeit);
