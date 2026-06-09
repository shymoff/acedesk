# Architektura aplikacji

## Stos technologiczny

```
Przeglądarka
    │  HTTP + cookie ACCESS_TOKEN (JWT)
    ▼
Spring Security (JwtCookieFilter → SecurityContext, reguły ról)
    │
Spring MVC (Controllers)
    │
    ├── Thymeleaf (renderowanie HTML, tagi sec:)
    │
Service Layer
    │
Spring Data JPA (Repositories)
    │
H2 Database (plik .mv.db)
```

## Struktura katalogów

```
korty/
├── pom.xml                          # Konfiguracja Maven / zależności
├── docs/                            # Dokumentacja
└── src/
    └── main/
        ├── java/pl/korty/tennis/
        │   ├── TennisApplication.java       # Punkt wejścia Spring Boot
        │   ├── config/
        │   │   └── DataInitializer.java     # Seed kont startowych (admin/user)
        │   ├── security/
        │   │   ├── SecurityConfig.java      # Reguły dostępu, BCrypt, łańcuch filtrów
        │   │   ├── JwtService.java          # Generowanie/walidacja tokenów JWT
        │   │   ├── JwtCookieFilter.java     # Odczyt tokenu z cookie → SecurityContext
        │   │   └── CustomUserDetailsService.java
        │   ├── entity/
        │   │   ├── Court.java               # Encja: kort
        │   │   ├── Reservation.java         # Encja: rezerwacja
        │   │   └── User.java                # Encja: użytkownik (rola USER/ADMIN)
        │   ├── repository/
        │   │   ├── CourtRepository.java     # Zapytania JPA dla kortów
        │   │   ├── ReservationRepository.java
        │   │   └── UserRepository.java
        │   ├── service/
        │   │   ├── CourtService.java        # Logika biznesowa kortów
        │   │   ├── ReservationService.java  # Logika biznesowa rezerwacji
        │   │   └── UserService.java         # Rejestracja, bieżący użytkownik
        │   └── controller/
        │       ├── HomeController.java      # Dashboard zależny od roli
        │       ├── AuthController.java      # Logowanie / rejestracja / wylogowanie
        │       ├── CourtController.java     # CRUD kortów (tylko ADMIN)
        │       └── ReservationController.java
        └── resources/
            ├── application.properties       # Konfiguracja (w tym JWT)
            ├── data.sql                     # Dane startowe kortów
            ├── templates/                   # Szablony Thymeleaf
            │   ├── index.html               # Dashboard
            │   ├── fragments/
            │   │   └── nav.html             # Pasek nawigacji zależny od roli (sec:)
            │   ├── auth/
            │   │   ├── login.html
            │   │   └── register.html
            │   ├── courts/
            │   │   ├── list.html
            │   │   └── form.html
            │   └── reservations/
            │       ├── list.html
            │       ├── form.html
            │       └── calendar.html        # Siatka godzin: wolne/zajęte sloty
            └── static/css/
                └── style.css                # Style CSS (bez zewnętrznych frameworków)
```

## Warstwa encji

Trzy encje JPA:

```
User 1 ──── * Reservation * ──── 1 Court
```

Każda rezerwacja wskazuje na dokładnie jeden kort (`@ManyToOne`) oraz na użytkownika, który ją utworzył
(`@ManyToOne`, kolumna `user_id`). Kort może mieć wiele rezerwacji (`@OneToMany`).
Pola `player_name`/`phone` w rezerwacji są kopiowane z konta użytkownika przy zapisie (nie z formularza).

## Warstwa serwisów

Serwisy zawierają całą logikę biznesową — kontrolery nie wykonują żadnych operacji na danych, tylko delegują do serwisów.

**CourtService** — CRUD kortów, zmiana aktywności.

**ReservationService** — tworzenie rezerwacji z walidacją:
1. Sprawdzenie czy godziny są poprawne (koniec > start)
2. Sprawdzenie czy data nie jest w przeszłości
3. Sprawdzenie kolizji z istniejącymi rezerwacjami (zapytanie JPQL)
4. Automatyczne obliczenie kwoty (`godziny × cena/h`)

Dodatkowo udostępnia `findByUser(...)` (rezerwacje danego użytkownika dla widoku „Moje rezerwacje").

**UserService** — rejestracja użytkownika (hash hasła BCrypt, rola USER, kontrola unikalności loginu)
oraz `currentUser()` zwracający zalogowanego użytkownika z `SecurityContext`.

## Warstwa bezpieczeństwa

Uwierzytelnianie jest bezstanowe (JWT), kompatybilne z renderowaniem po stronie serwera (Thymeleaf):

1. `AuthController` weryfikuje login/hasło przez `AuthenticationManager`, a `JwtService` generuje token
   HS-256 z `sub` = login i claimem `role`. Token trafia do cookie **HttpOnly** `ACCESS_TOKEN`.
2. Przy każdym żądaniu `JwtCookieFilter` odczytuje cookie, waliduje token i ustawia uwierzytelnienie
   w `SecurityContextHolder` (na podstawie `CustomUserDetailsService`).
3. `SecurityConfig` definiuje reguły dostępu:
   - publiczne: `/login`, `/register`, `/css/**`, `/h2-console/**`, `/error`,
   - tylko ADMIN: `/courts/**`, `/admin/**`,
   - reszta: wymaga zalogowania.
   Brak uwierzytelnienia → przekierowanie na `/login`; zalogowany bez uprawnień → `403`.

CSRF jest wyłączony dla uproszczenia formularzy (dług techniczny dla środowiska wewnętrznego).

## Warstwa kontrolerów

Kontrolery są czysto webowe: odbierają żądania HTTP, wywołują serwisy, przekazują dane do szablonów Thymeleaf i obsługują przekierowania z flash messages. Widoki zależą od roli — `HomeController` i `ReservationController` pokazują pełne dane administratorowi, a użytkownikowi tylko jego rezerwacje.

## Baza danych

Aplikacja używa H2 w trybie plikowym (`jdbc:h2:file:./data/tennis`). Schemat jest zarządzany przez Hibernate (`spring.jpa.hibernate.ddl-auto=update`) — tabele (`court`, `reservation`, `app_user`) są tworzone automatycznie przy starcie. Dane startowe kortów (`data.sql`) uruchamiane są po utworzeniu schematu dzięki `spring.jpa.defer-datasource-initialization=true` i `spring.sql.init.mode=always`; konta użytkowników seeduje `DataInitializer`.

Przejście na PostgreSQL lub MySQL wymaga tylko zmiany `application.properties` i dodania odpowiedniego sterownika JDBC do `pom.xml`.
