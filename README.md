# AceDesk — Dokumentacja

Aplikacja webowa do zarządzania kortami tenisowymi i rezerwacjami, zbudowana w Java 17+ / Spring Boot 3.2.
Dostęp jest chroniony logowaniem opartym o **JWT** (token w cookie HttpOnly) z dwiema rolami:

- **USER** — rezerwuje korty w kalendarzu i przegląda swoje rezerwacje.
- **ADMIN** — zarządza kortami (dodawanie, edycja, dezaktywacja, usuwanie) i widzi wszystkie rezerwacje.

## Spis treści

- [Wymagania](docs/wymagania.md)
- [Uruchomienie](docs/uruchomienie.md)
- [Architektura](docs/architektura.md)
- [Model danych](docs/model-danych.md)
- [API i endpointy](docs/endpointy.md)

## Szybki start

```bash
cd korty
mvn spring-boot:run
```

Aplikacja dostępna pod: `http://localhost:8081`

Konta startowe (tworzone automatycznie przy pierwszym uruchomieniu):

| Login | Hasło | Rola |
|-------|-------|------|
| `admin` | `admin123` | ADMIN |
| `user` | `user123` | USER |

> **Uwaga:** Domyślne hasła służą wyłącznie do celów demonstracyjnych. Przed wdrożeniem produkcyjnym należy je zmienić.

Nowe konta USER można też zakładać samodzielnie pod `/register`.
