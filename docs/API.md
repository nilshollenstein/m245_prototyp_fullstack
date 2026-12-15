# ParkShare API

Dokumentation der REST-API für das Frontend. Die interaktive Variante mit „Try it out“ gibt es in der Swagger UI:
**http://localhost:8080/swagger-ui.html** (OpenAPI-JSON: http://localhost:8080/v3/api-docs).

## Grundlagen

| | |
|---|---|
| Base-URL | `http://localhost:8080/api` (Port über `BACKEND_PORT` in `.env` änderbar) |
| Format | JSON (`Content-Type: application/json`) |
| CORS | erlaubt für `http://localhost:3000` (über `CORS_ORIGINS` änderbar) |
| Zeiten | Schweizer Lokalzeit ohne Zeitzone, ISO-Format `YYYY-MM-DDTHH:mm:ss`. Sekunden dürfen fehlen, der Wert eines `<input type="datetime-local">` (`2026-12-20T10:00`) passt direkt. Buchungszeiten werden auf Minuten abgeschnitten. |
| Geldbeträge | JSON-Zahl in CHF mit 2 Nachkommastellen, z. B. `5.25` |
| Testbenutzer (Profil `dev`) | `anna@example.com` und `ben@example.com`, Passwort jeweils `test1234` |

## Login und Token

1. `POST /api/auth/login` (oder `/api/auth/registrieren`) liefert ein JWT im Feld `token`.
2. Bei allen geschützten Endpunkten wird es im Header mitgeschickt:

   ```
   Authorization: Bearer <token>
   ```

3. Das Token ist 24 Stunden gültig (`JWT_GUELTIGKEIT`). Danach antwortet die API mit `401`, und der Benutzer muss sich neu anmelden.

Ohne Login erreichbar sind nur: Registrieren, Login, die Parkplatz-Suche, die Detailansicht eines Parkplatzes und seine Belegung.

> Ein abgelaufenes oder ungültiges Token führt **auch bei öffentlichen Endpunkten** zu `401`. Das Frontend sollte ein solches Token verwerfen (ausloggen) und die Anfrage ohne Token wiederholen.

```ts
const res = await fetch(`${API_URL}/parkplaetze/meine`, {
  headers: { Authorization: `Bearer ${token}` },
});
```

## Fehlerformat

Alle Fehler kommen einheitlich als [Problem Details (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457) mit `Content-Type: application/problem+json`:

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Der Parkplatz ist in diesem Zeitraum bereits gebucht.",
  "instance": "/api/buchungen"
}
```

`detail` ist eine deutsche Meldung, die direkt angezeigt werden kann. Bei Validierungsfehlern (`400`) gibt es zusätzlich `fehler` mit einer Meldung pro Feld:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Ungültige Eingabe.",
  "instance": "/api/parkplaetze",
  "fehler": {
    "plz": "muss aus 4 Ziffern bestehen",
    "preisProStunde": "muss größer oder gleich 0 sein"
  }
}
```

| Status | Bedeutung |
|---|---|
| `400` | Ungültige Eingabe oder fachlich ungültiger Zeitraum |
| `401` | Nicht angemeldet, Token ungültig/abgelaufen oder Login fehlgeschlagen |
| `403` | Angemeldet, aber nicht berechtigt (z. B. nicht der Besitzer) |
| `404` | Nicht gefunden (auch: Parkplatz entfernt) |
| `409` | Konflikt (E-Mail vergeben, Zeitraum belegt, eigener Parkplatz) |
| `500` | Unerwarteter Serverfehler |

## Endpunkte

| Methode | Pfad | Login | Zweck |
|---|---|---|---|
| POST | `/api/auth/registrieren` | – | Konto anlegen |
| POST | `/api/auth/login` | – | Anmelden |
| GET | `/api/auth/me` | ✔ | Eigenes Profil |
| GET | `/api/parkplaetze` | – | Aktive Parkplätze suchen |
| GET | `/api/parkplaetze/{id}` | – | Parkplatz-Details |
| GET | `/api/parkplaetze/{id}/belegung` | – | Belegte Zeiträume |
| GET | `/api/parkplaetze/meine` | ✔ | Eigene Parkplätze |
| POST | `/api/parkplaetze` | ✔ | Parkplatz erfassen |
| PUT | `/api/parkplaetze/{id}` | ✔ | Parkplatz bearbeiten (nur Besitzer) |
| DELETE | `/api/parkplaetze/{id}` | ✔ | Parkplatz entfernen (nur Besitzer) |
| GET | `/api/parkplaetze/{id}/einnahmen` | ✔ | Einnahmen (nur Besitzer) |
| GET | `/api/parkplaetze/{id}/buchungen` | ✔ | Buchungen eines Parkplatzes (nur Besitzer) |
| POST | `/api/buchungen` | ✔ | Parkplatz buchen |
| GET | `/api/buchungen/meine` | ✔ | Eigene Buchungen |

In den curl-Beispielen steht `$TOKEN` für das Token aus dem Login.

---

### POST `/api/auth/registrieren`

Legt ein Konto an und meldet direkt an. **Login:** nicht nötig.

Request (`RegistrierenRequest`):

```json
{ "email": "carla@example.com", "passwort": "geheim123", "vorname": "Carla", "nachname": "Meier" }
```

- `email`: gültige E-Mail, max. 255 Zeichen. Wird in Kleinbuchstaben gespeichert.
- `passwort`: mindestens 8 Zeichen und höchstens 72 Bytes (UTF-8, Umlaute zählen doppelt, BCrypt-Grenze)
- `vorname`, `nachname`: Pflichtfelder, je max. 100 Zeichen

Response `201` (`AuthResponse`):

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "benutzer": { "id": 3, "email": "carla@example.com", "vorname": "Carla", "nachname": "Meier" }
}
```

Statuscodes: `201`, `400` (Validierung), `409` (E-Mail bereits registriert)

```bash
curl -X POST http://localhost:8080/api/auth/registrieren \
  -H "Content-Type: application/json" \
  -d '{"email":"carla@example.com","passwort":"geheim123","vorname":"Carla","nachname":"Meier"}'
```

### POST `/api/auth/login`

**Login:** nicht nötig.

Request (`LoginRequest`):

```json
{ "email": "anna@example.com", "passwort": "test1234" }
```

Response `200`: `AuthResponse` wie bei Registrieren.

Statuscodes: `200`, `400` (Felder leer), `401` („E-Mail oder Passwort ist falsch.“)

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"anna@example.com","passwort":"test1234"}'
```

### GET `/api/auth/me`

Liefert den angemeldeten Benutzer. **Login:** nötig.

Response `200` (`Benutzer`):

```json
{ "id": 1, "email": "anna@example.com", "vorname": "Anna", "nachname": "Muster" }
```

Statuscodes: `200`, `401`

```bash
curl http://localhost:8080/api/auth/me -H "Authorization: Bearer $TOKEN"
```

---

### GET `/api/parkplaetze`

Sucht aktive Parkplätze, die neuesten zuerst. **Login:** nicht nötig.

Query-Parameter (beide optional, kombinierbar):

- `ort`: Teil des Ortsnamens, Gross-/Kleinschreibung egal (`zür` findet „Zürich“)
- `plz`: exakte Postleitzahl

Response `200`: Liste von `Parkplatz`

```json
[
  {
    "id": 1,
    "besitzerId": 1,
    "strasse": "Bahnhofstrasse",
    "hausnummer": "5",
    "plz": "8001",
    "ort": "Zürich",
    "platznummer": "12",
    "preisProStunde": 3.00,
    "beschreibung": "Tiefgarage, 2. UG",
    "aktiv": true,
    "erstelltAm": "2026-12-15T12:09:05.437685"
  }
]
```

Mit `besitzerId` lässt sich erkennen, ob ein Parkplatz dem angemeldeten Benutzer gehört (Vergleich mit `me.id`), z. B. um den „Buchen“-Button auszublenden.

Statuscodes: `200`

```bash
curl "http://localhost:8080/api/parkplaetze?ort=z%C3%BCrich&plz=8001"
```

> Umlaute in der URL müssen kodiert sein. `fetch` und `URLSearchParams` erledigen das automatisch, bei curl `--data-urlencode` oder `%C3%BC` verwenden.

### GET `/api/parkplaetze/{id}`

Details eines aktiven Parkplatzes. **Login:** nicht nötig.

Response `200`: `Parkplatz`

Statuscodes: `200`, `404` (unbekannt oder entfernt)

```bash
curl http://localhost:8080/api/parkplaetze/1
```

### GET `/api/parkplaetze/{id}/belegung`

Belegte Zeiträume, die noch nicht vorbei sind, aufsteigend sortiert und ohne Angaben zum Mieter. Damit kann das Frontend freie Zeiten anzeigen, bevor gebucht wird. **Login:** nicht nötig.

Response `200`: Liste von `Belegung`

```json
[
  { "startZeit": "2026-12-16T08:00:00", "endZeit": "2026-12-16T12:00:00" }
]
```

Statuscodes: `200`, `404`

```bash
curl http://localhost:8080/api/parkplaetze/1/belegung
```

### GET `/api/parkplaetze/meine`

Alle eigenen Parkplätze, **auch entfernte** (`aktiv: false`), damit deren Einnahmen und Buchungen weiter abrufbar sind. **Login:** nötig.

Response `200`: Liste von `Parkplatz`

Statuscodes: `200`, `401`

```bash
curl http://localhost:8080/api/parkplaetze/meine -H "Authorization: Bearer $TOKEN"
```

### POST `/api/parkplaetze`

Erfasst einen Parkplatz, der angemeldete Benutzer wird Besitzer. **Login:** nötig.

Request (`ParkplatzRequest`):

```json
{
  "strasse": "Seestrasse",
  "hausnummer": "20",
  "plz": "8002",
  "ort": "Zürich",
  "platznummer": null,
  "preisProStunde": 2.50,
  "beschreibung": "Aussenparkplatz vor dem Haus"
}
```

| Feld | Pflicht | Regel |
|---|---|---|
| `strasse` | ✔ | max. 255 Zeichen |
| `hausnummer` | | max. 20 Zeichen |
| `plz` | ✔ | genau 4 Ziffern |
| `ort` | ✔ | max. 100 Zeichen |
| `platznummer` | | max. 20 Zeichen |
| `preisProStunde` | ✔ | ≥ 0, max. 2 Nachkommastellen |
| `beschreibung` | | max. 2000 Zeichen |

Leere optionale Felder werden als `null` gespeichert.

Response `201`: `Parkplatz`

Statuscodes: `201`, `400`, `401`

```bash
curl -X POST http://localhost:8080/api/parkplaetze \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"strasse":"Seestrasse","hausnummer":"20","plz":"8002","ort":"Zürich","preisProStunde":2.50}'
```

### PUT `/api/parkplaetze/{id}`

Ersetzt alle Angaben eines Parkplatzes. **Login:** nötig, nur der Besitzer.

Request: `ParkplatzRequest` (alle Felder schicken). Response `200`: `Parkplatz`

Bestehende Buchungen behalten ihren Preis, ein neuer `preisProStunde` gilt nur für neue Buchungen.

Statuscodes: `200`, `400`, `401`, `403` (nicht Besitzer), `404` (unbekannt oder entfernt)

```bash
curl -X PUT http://localhost:8080/api/parkplaetze/2 \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"strasse":"Seestrasse","hausnummer":"20","plz":"8002","ort":"Zürich","preisProStunde":3.00}'
```

### DELETE `/api/parkplaetze/{id}`

Entfernt einen Parkplatz (Soft Delete: `aktiv = false`). Er verschwindet aus Suche und Details und ist nicht mehr buchbar. Bestehende Buchungen und Einnahmen bleiben erhalten. **Login:** nötig, nur der Besitzer.

Response `204` ohne Body.

Statuscodes: `204`, `401`, `403`, `404` (unbekannt oder schon entfernt)

```bash
curl -X DELETE http://localhost:8080/api/parkplaetze/2 -H "Authorization: Bearer $TOKEN"
```

### GET `/api/parkplaetze/{id}/einnahmen`

Summe aller Buchungen eines eigenen Parkplatzes, auch wenn er entfernt wurde. **Login:** nötig, nur der Besitzer.

Response `200` (`Einnahmen`):

```json
{ "parkplatzId": 1, "anzahlBuchungen": 2, "total": 17.25 }
```

Statuscodes: `200`, `401`, `403`, `404`

```bash
curl http://localhost:8080/api/parkplaetze/1/einnahmen -H "Authorization: Bearer $TOKEN"
```

### GET `/api/parkplaetze/{id}/buchungen`

Alle Buchungen eines eigenen Parkplatzes, aufsteigend nach Startzeit, inklusive Name des Mieters. **Login:** nötig, nur der Besitzer.

Response `200`: Liste von `Buchung`

Statuscodes: `200`, `401`, `403`, `404`

```bash
curl http://localhost:8080/api/parkplaetze/1/buchungen -H "Authorization: Bearer $TOKEN"
```

---

### POST `/api/buchungen`

Bucht einen Parkplatz. Der Preis wird im Backend berechnet (`preisProStunde × Minuten / 60`, auf 2 Stellen gerundet). Ein mitgeschickter Preis wird ignoriert. Eine echte Zahlung gibt es nicht. **Login:** nötig.

Request (`BuchungRequest`):

```json
{ "parkplatzId": 1, "startZeit": "2026-12-18T09:00", "endZeit": "2026-12-18T10:45" }
```

Response `201` (`Buchung`):

```json
{
  "id": 3,
  "parkplatz": {
    "id": 1, "strasse": "Bahnhofstrasse", "hausnummer": "5",
    "plz": "8001", "ort": "Zürich", "platznummer": "12"
  },
  "mieter": { "id": 2, "vorname": "Ben", "nachname": "Beispiel" },
  "startZeit": "2026-12-18T09:00:00",
  "endZeit": "2026-12-18T10:45:00",
  "gesamtpreis": 5.25,
  "erstelltAm": "2026-12-15T12:09:18.828352"
}
```

| Status | Wann |
|---|---|
| `201` | Gebucht |
| `400` | Felder fehlen, `startZeit` liegt nicht in der Zukunft oder nicht vor `endZeit`, Gesamtpreis über 99 999 999.99 |
| `401` | Nicht angemeldet |
| `404` | Parkplatz unbekannt oder entfernt |
| `409` | Eigener Parkplatz oder Überschneidung mit einer bestehenden Buchung |

Direkt aneinandergrenzende Buchungen (Ende 10:00, nächster Start 10:00) sind erlaubt.

```bash
curl -X POST http://localhost:8080/api/buchungen \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"parkplatzId":1,"startZeit":"2026-12-18T09:00","endZeit":"2026-12-18T10:45"}'
```

### GET `/api/buchungen/meine`

Eigene Buchungen als Mieter, die neuesten Startzeiten zuerst. Buchungen entfernter Parkplätze sind weiterhin enthalten. **Login:** nötig.

Response `200`: Liste von `Buchung`

Statuscodes: `200`, `401`

```bash
curl http://localhost:8080/api/buchungen/meine -H "Authorization: Bearer $TOKEN"
```

## TypeScript-Typen

Zum Kopieren ins Next.js-Projekt, z. B. nach `frontend/lib/api-types.ts`:

```ts
/** Lokalzeit Schweiz ohne Zeitzone, z. B. "2026-12-18T09:00:00" */
export type LocalDateTime = string;

// --- Auth ---

export interface RegistrierenRequest {
  email: string;
  passwort: string;
  vorname: string;
  nachname: string;
}

export interface LoginRequest {
  email: string;
  passwort: string;
}

export interface Benutzer {
  id: number;
  email: string;
  vorname: string;
  nachname: string;
}

export interface AuthResponse {
  token: string;
  benutzer: Benutzer;
}

// --- Parkplatz ---

export interface ParkplatzRequest {
  strasse: string;
  hausnummer?: string | null;
  plz: string;
  ort: string;
  platznummer?: string | null;
  preisProStunde: number;
  beschreibung?: string | null;
}

export interface Parkplatz {
  id: number;
  besitzerId: number;
  strasse: string;
  hausnummer: string | null;
  plz: string;
  ort: string;
  platznummer: string | null;
  preisProStunde: number;
  beschreibung: string | null;
  aktiv: boolean;
  erstelltAm: LocalDateTime;
}

export interface ParkplatzSuche {
  ort?: string;
  plz?: string;
}

export interface Belegung {
  startZeit: LocalDateTime;
  endZeit: LocalDateTime;
}

export interface Einnahmen {
  parkplatzId: number;
  anzahlBuchungen: number;
  total: number;
}

// --- Buchung ---

export interface BuchungRequest {
  parkplatzId: number;
  startZeit: LocalDateTime;
  endZeit: LocalDateTime;
}

export interface ParkplatzKurz {
  id: number;
  strasse: string;
  hausnummer: string | null;
  plz: string;
  ort: string;
  platznummer: string | null;
}

export interface MieterKurz {
  id: number;
  vorname: string;
  nachname: string;
}

export interface Buchung {
  id: number;
  parkplatz: ParkplatzKurz;
  mieter: MieterKurz;
  startZeit: LocalDateTime;
  endZeit: LocalDateTime;
  gesamtpreis: number;
  erstelltAm: LocalDateTime;
}

// --- Fehler ---

export interface ApiFehler {
  type: string;
  title: string;
  status: number;
  detail: string;
  instance: string;
  /** nur bei 400-Validierungsfehlern: Feldname -> Meldung */
  fehler?: Record<string, string>;
}
```
