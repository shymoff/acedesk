# Endpointy aplikacji

Aplikacja używa klasycznego wzorca POST-Redirect-GET. Wszystkie formularze wysyłają dane metodą POST; po udanej operacji następuje przekierowanie GET z flash message.

## Dostęp i role

Wszystkie ścieżki poza `/login`, `/register`, `/css/**`, `/h2-console/**` i `/error` wymagają zalogowania
(token JWT w cookie `ACCESS_TOKEN`). Kolumna **Dostęp** w tabelach poniżej oznacza wymaganą rolę:

- **publiczny** — bez logowania,
- **zalogowany** — USER lub ADMIN,
- **ADMIN** — tylko administrator (USER otrzyma `403`).

Brak ważnego tokenu → przekierowanie na `/login`.

## Uwierzytelnianie

| Metoda | URL | Dostęp | Opis |
|--------|-----|--------|------|
| GET | `/login` | publiczny | Formularz logowania |
| POST | `/login` | publiczny | Logowanie; ustawia cookie JWT i przekierowuje (ADMIN → `/`, USER → `/reservations/calendar`) |
| GET | `/register` | publiczny | Formularz rejestracji |
| POST | `/register` | publiczny | Założenie konta USER → `/login?registered` |
| POST | `/logout` | zalogowany | Wylogowanie — czyści cookie → `/login?logout` |

### Parametry logowania (`POST /login`)

| Pole | Typ | Wymagane |
|------|-----|----------|
| `username` | String | Tak |
| `password` | String | Tak |

### Parametry rejestracji (`POST /register`)

| Pole | Typ | Wymagane | Walidacja |
|------|-----|----------|-----------|
| `username` | String | Tak | unikalny, max 100 znaków |
| `password` | String | Tak | — |
| `fullName` | String | Tak | max 150 znaków |
| `phone` | String | Tak | dokładnie 9 cyfr |

---

## Dashboard

| Metoda | URL | Dostęp | Opis |
|--------|-----|--------|------|
| GET | `/` | zalogowany | ADMIN: statystyki, rezerwacje dziś, korty. USER: „Moje nadchodzące rezerwacje" + lista kortów |

---

## Korty `/courts` — tylko ADMIN

Wszystkie poniższe endpointy wymagają roli **ADMIN**.

| Metoda | URL | Opis |
|--------|-----|------|
| GET | `/courts` | Lista wszystkich kortów |
| GET | `/courts/new` | Formularz dodawania nowego kortu |
| GET | `/courts/{id}/edit` | Formularz edycji kortu |
| POST | `/courts/save` | Zapis nowego lub edytowanego kortu |
| POST | `/courts/{id}/toggle` | Przełączenie aktywności kortu |
| POST | `/courts/{id}/delete` | Usunięcie kortu (niemożliwe jeśli ma rezerwacje) |

### Parametry formularza kortu (`POST /courts/save`)

| Pole | Typ | Wymagane | Walidacja |
|------|-----|----------|-----------|
| `id` | Long | Nie (edycja) | — |
| `name` | String | Tak | max 100 znaków |
| `surface` | Enum | Tak | CLAY / HARD / GRASS / CARPET |
| `indoor` | Boolean | Nie | domyślnie false |
| `pricePerHour` | Decimal | Tak | >= 1.00 |
| `active` | Boolean | Nie | domyślnie true |

---

## Rezerwacje `/reservations` — zalogowany

| Metoda | URL | Dostęp | Opis |
|--------|-----|--------|------|
| GET | `/reservations` | zalogowany | ADMIN: wszystkie rezerwacje. USER: tylko własne („Moje rezerwacje") |
| GET | `/reservations/new` | zalogowany | Formularz nowej rezerwacji |
| GET | `/reservations/new?courtId={id}&date={d}&start={hh:mm}&end={hh:mm}` | zalogowany | Formularz z wypełnionym kortem, datą i godzinami (z klikniętego slotu) |
| POST | `/reservations/save` | zalogowany | Zapis nowej rezerwacji (dane gracza brane z konta) |
| POST | `/reservations/{id}/cancel` | zalogowany | Anulowanie (USER tylko własnej, ADMIN dowolnej) |
| GET | `/reservations/calendar` | zalogowany | Kalendarz dnia bieżącego — siatka godzin 08:00–22:00 |
| GET | `/reservations/calendar?date=YYYY-MM-DD` | zalogowany | Kalendarz dla wybranej daty |

### Kalendarz (siatka slotów)

Widok `/reservations/calendar` pokazuje dla każdego aktywnego kortu godzinowe sloty 08:00–22:00:
**zielone** sloty są wolne i klikalne (prowadzą do `/reservations/new` z wypełnionymi danymi),
**czerwone** są zajęte. USER nie widzi danych innych osób na zajętych slotach (tylko „zajęte"),
ADMIN widzi nazwisko rezerwującego.

### Parametry formularza rezerwacji (`POST /reservations/save`)

Imię/nazwisko i telefon nie są pobierane z formularza — ustawiane są z konta zalogowanego użytkownika.

| Pole | Typ | Wymagane | Walidacja |
|------|-----|----------|-----------|
| `court.id` | Long | Tak | musi istnieć w bazie |
| `date` | LocalDate | Tak | format `yyyy-MM-dd`, >= dzisiaj |
| `startTime` | LocalTime | Tak | format `HH:mm` |
| `endTime` | LocalTime | Tak | format `HH:mm`, > startTime |

### Błędy walidacji rezerwacji

| Kod błędu | Komunikat |
|-----------|-----------|
| Kolizja terminu | "Wybrany termin jest już zajęty" |
| Data w przeszłości | "Nie można rezerwować w przeszłości" |
| Zły zakres godzin | "Godzina zakończenia musi być późniejsza niż rozpoczęcia" |

---

## Panel H2

| URL | Opis |
|-----|------|
| `/h2-console` | Konsola administracyjna bazy danych H2 |

Dostępna tylko w trybie deweloperskim. W środowisku produkcyjnym należy wyłączyć ustawieniem `spring.h2.console.enabled=false`.
