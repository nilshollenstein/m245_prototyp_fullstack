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

