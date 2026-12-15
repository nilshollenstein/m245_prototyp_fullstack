# M450 Fullstack Prototyp

## Technologie
- Frontend: Next.js, da das Team damit am vertrautesten ist
- Backend: Springboot, nach Vorgabe
- Datenbank: PostgreSQL, da das Team damit am vertrautesten ist

Die Technologien wurden vor allem deshalb gewählt, da das Team mit ihnen und den zugehörigen Tools am vertrautesten ist.

## Anforderungen
### Funktionale Anforderungen
- Parkplätze müssen erfasst werden können mit Preis, Ort etc
- Parkplätze müssen buchbar sein (keine echte Zahlung)
- Parkplätze müssen wieder entfernbar sein
- Personen müssen unterscheidbar sein (Login)

#### Optional aber wäre gut:
- Parkplätze auf einer Karte anzeigen und auswählbar machen
- Zusammenfassung der Einnahmen eines Parkplatz

### Nicht Funktional:
- Datenpersistenz

## Architektur
```mermaid
flowchart LR
    U[Benutzer<br/>Browser / Handy] --> FE
    subgraph Docker Compose
        FE[Frontend<br/>Next.js<br/>Port 3000]
        BE[Backend<br/>Spring Boot REST-API<br/>Port 8080]
        DB[(Datenbank<br/>PostgreSQL<br/>Port 5432)]
    end
    FE -- "HTTP / JSON" --> BE
    BE -- "JPA / JDBC" --> DB
```

- **Frontend (Next.js):** Useroberfläche, löst die Logik im Backend aus
- **Backend (Spring Boot):** Enthält alle Geschäftslogik wie Login, Buchen, reservieren etc.
- **Datenbank (PostgreSQL):** Speichert Benutzer, Parkplätze und Buchungen dauerhaft.

## Datenmodell

```mermaid
erDiagram
    BENUTZER ||--o{ PARKPLATZ : "vermietet"
    BENUTZER ||--o{ BUCHUNG : "bucht"
    PARKPLATZ ||--o{ BUCHUNG : "wird gebucht in"

    BENUTZER {
        bigint id PK
        varchar email UK
        varchar passwort_hash
        varchar vorname
        varchar nachname
        timestamp erstellt_am
    }

    PARKPLATZ {
        bigint id PK
        bigint besitzer_id FK
        varchar strasse
        varchar hausnummer
        varchar plz
        varchar ort
        varchar platznummer
        decimal preis_pro_stunde
        text beschreibung
        boolean aktiv
        timestamp erstellt_am
    }

    BUCHUNG {
        bigint id PK
        bigint parkplatz_id FK
        bigint mieter_id FK
        timestamp start_zeit
        timestamp end_zeit
        decimal gesamtpreis
        timestamp erstellt_am
    }
```

### Entitäten

* Benutzer: Person mit Login. Kann Parkplätze vermieten und selbst buchen. Das Passwort wird nur als Hash gespeichert.
* Parkplatz: Inserierter Parkplatz mit Adresse, Platznummer, Preis pro Stunde und Beschreibung. Gehört genau einem Benutzer.
* Buchung: Verbindet einen Parkplatz mit einem Mieter für einen Zeitraum. Der Gesamtpreis wird beim Buchen berechnet, eine echte Zahlung gibt es nicht.

### Beziehungen

* Ein Benutzer kann keinen oder mehrere Parkplätze vermieten (1:n).
* Ein Benutzer kann keine oder mehrere Buchungen machen (1:n).
* Ein Parkplatz kann keine oder mehrere Buchungen haben (1:n).

Wird ein Parkplatz entfernt, wird er nur auf `aktiv = false` gesetzt, damit alte Buchungen erhalten bleiben (Datenpersistenz). Die Einnahmen eines Parkplatzes sind die Summe von `gesamtpreis` seiner Buchungen und brauchen deshalb keine eigene Tabelle.

## Backend starten

Voraussetzungen: Docker. Für den lokalen Start ohne Docker zusätzlich ein JDK 21 oder neuer.

Zuerst die Umgebungsvariablen anlegen und in `.env` einen eigenen `JWT_SECRET` (mindestens 32 Zeichen) eintragen:

```bash
cp .env.example .env
```

### Mit Docker Compose (Datenbank und Backend)

```bash
docker compose up -d --build
```

- API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html
- API-Dokumentation für das Frontend: [docs/API.md](docs/API.md)

Das Backend legt das Schema beim Start mit Flyway an (`backend/src/main/resources/db/migration`). Im Profil `dev` (Standard in Docker Compose) kommen Testdaten dazu: zwei Benutzer, fünf Parkplätze in Zürich und zwei Buchungen.

| Testbenutzer | Passwort |
|---|---|
| `anna@example.com` | `test1234` |
| `ben@example.com` | `test1234` |

Ist Port 8080 belegt oder von Windows reserviert (`netsh interface ipv4 show excludedportrange protocol=tcp`), in `.env` z. B. `BACKEND_PORT=9080` setzen.

Datenbank komplett zurücksetzen (löscht alle Daten):

```bash
docker compose down -v
```

### Lokal (nur die Datenbank in Docker)

```bash
docker compose up -d db
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Das Backend liest die `.env` im Repo-Root automatisch.

### Tests

```bash
cd backend
./mvnw verify
```

Die Integrationstests starten mit Testcontainers eine eigene PostgreSQL-Datenbank, Docker muss also laufen.

### Datenbank-Verbindung

| Einstellung | Wert |
|---|---|
| Host | `localhost` |
| Port | `5432` |
| Datenbank | `parkshare` |
| Benutzer | `parkshare` |
| Passwort | `parkshare` |
