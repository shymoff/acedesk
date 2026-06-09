# Model danych

## Tabela `APP_USER` — Użytkownik

| Kolumna | Typ | Ograniczenia | Opis |
|---------|-----|-------------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Identyfikator |
| `username` | VARCHAR(100) | NOT NULL, UNIQUE | Login |
| `password` | VARCHAR | NOT NULL | Hasło (hash BCrypt) |
| `full_name` | VARCHAR(150) | NOT NULL | Imię i nazwisko |
| `phone` | VARCHAR | NOT NULL, 9 cyfr | Numer telefonu |
| `role` | VARCHAR(20) | NOT NULL | Rola (`USER` / `ADMIN`) |
| `enabled` | BOOLEAN | NOT NULL, DEFAULT TRUE | Czy konto aktywne |

> Tabela nazywa się `app_user`, ponieważ `user` jest słowem zarezerwowanym w H2.

---

## Tabela `COURT` — Kort

| Kolumna | Typ | Ograniczenia | Opis |
|---------|-----|-------------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Identyfikator |
| `name` | VARCHAR(100) | NOT NULL | Nazwa kortu |
| `surface` | VARCHAR(20) | NOT NULL | Nawierzchnia (enum) |
| `indoor` | BOOLEAN | NOT NULL | Czy kryty |
| `price_per_hour` | DECIMAL(8,2) | NOT NULL, >= 1.00 | Cena za godzinę w PLN |
| `active` | BOOLEAN | NOT NULL, DEFAULT TRUE | Czy dostępny do rezerwacji |

### Dozwolone wartości `surface`

| Wartość | Wyświetlana nazwa |
|---------|-----------------|
| `CLAY` | Mączka |
| `HARD` | Twarda |
| `GRASS` | Trawa |
| `CARPET` | Dywan |

---

## Tabela `RESERVATION` — Rezerwacja

| Kolumna | Typ | Ograniczenia | Opis |
|---------|-----|-------------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Identyfikator |
| `court_id` | BIGINT | FK → COURT.id, NOT NULL | Powiązany kort |
| `user_id` | BIGINT | FK → APP_USER.id | Użytkownik, który utworzył rezerwację |
| `player_name` | VARCHAR(150) | — | Imię i nazwisko (kopiowane z konta) |
| `phone` | VARCHAR | — | Numer telefonu (kopiowany z konta) |
| `date` | DATE | NOT NULL | Data rezerwacji |
| `start_time` | TIME | NOT NULL | Godzina rozpoczęcia |
| `end_time` | TIME | NOT NULL | Godzina zakończenia |
| `total_price` | DECIMAL(8,2) | — | Kwota (liczona automatycznie) |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE' | Status rezerwacji (enum) |

### Dozwolone wartości `status`

| Wartość | Wyświetlana nazwa |
|---------|-----------------|
| `ACTIVE` | Aktywna |
| `CANCELLED` | Anulowana |

---

## Reguły biznesowe

- **Brak kolizji** — dla aktywnych rezerwacji na tym samym korcie i tej samej dacie zakresy `[start_time, end_time)` nie mogą się nakładać.
- **Tylko przyszłość** — data rezerwacji musi być >= dzisiejszej daty.
- **Koniec po starcie** — `end_time > start_time`.
- **Automatyczna kwota** — `total_price = price_per_hour × (end_time - start_time) / 60 min`.
- **Anulowanie** — rezerwacji nie usuwa się z bazy; zmienia się status na `CANCELLED`. Anulowane rezerwacje nie blokują terminu.
- **Właściciel** — użytkownik (USER) może anulować tylko własne rezerwacje; administrator może anulować dowolną.

---

## Diagram relacji

```
┌─────────────────────────┐     ┌──────────────────────────────┐     ┌─────────────────────────┐
│        APP_USER         │     │         RESERVATION          │     │          COURT          │
├─────────────────────────┤     ├──────────────────────────────┤     ├─────────────────────────┤
│ id          BIGINT  PK  │◄──┐ │ id           BIGINT  PK      │ ┌──►│ id          BIGINT  PK  │
│ username    VARCHAR     │   └─│ user_id      BIGINT  FK      │ │   │ name        VARCHAR     │
│ password    VARCHAR     │     │ court_id     BIGINT  FK      │─┘   │ surface     VARCHAR     │
│ full_name   VARCHAR     │     │ player_name  VARCHAR         │     │ indoor      BOOLEAN     │
│ phone       VARCHAR     │     │ phone        VARCHAR         │     │ price_per_hour DECIMAL  │
│ role        VARCHAR     │     │ date         DATE            │     │ active      BOOLEAN     │
│ enabled     BOOLEAN     │     │ start_time   TIME            │     └─────────────────────────┘
└─────────────────────────┘     │ end_time     TIME            │
                                │ total_price  DECIMAL         │
                                │ status       VARCHAR         │
                                └──────────────────────────────┘
```
