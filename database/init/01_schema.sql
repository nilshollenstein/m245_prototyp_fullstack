-- Tabellen gemäss ER-Diagramm im README

CREATE TABLE benutzer (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    passwort_hash VARCHAR(255) NOT NULL,
    vorname       VARCHAR(100) NOT NULL,
    nachname      VARCHAR(100) NOT NULL,
    erstellt_am   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE parkplatz (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    besitzer_id      BIGINT        NOT NULL REFERENCES benutzer (id),
    strasse          VARCHAR(255)  NOT NULL,
    hausnummer       VARCHAR(20),
    plz              VARCHAR(4)    NOT NULL CHECK (plz ~ '^[0-9]{4}$'),
    ort              VARCHAR(100)  NOT NULL,
    platznummer      VARCHAR(20),
    preis_pro_stunde NUMERIC(10, 2) NOT NULL CHECK (preis_pro_stunde >= 0),
    beschreibung     TEXT,
    aktiv            BOOLEAN       NOT NULL DEFAULT TRUE,
    erstellt_am      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE buchung (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    parkplatz_id BIGINT         NOT NULL REFERENCES parkplatz (id),
    mieter_id    BIGINT         NOT NULL REFERENCES benutzer (id),
    start_zeit   TIMESTAMP      NOT NULL,
    end_zeit     TIMESTAMP      NOT NULL,
    gesamtpreis  NUMERIC(10, 2) NOT NULL CHECK (gesamtpreis >= 0),
    erstellt_am  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (end_zeit > start_zeit)
);

CREATE INDEX idx_parkplatz_besitzer ON parkplatz (besitzer_id);
CREATE INDEX idx_buchung_parkplatz ON buchung (parkplatz_id);
CREATE INDEX idx_buchung_mieter ON buchung (mieter_id);
