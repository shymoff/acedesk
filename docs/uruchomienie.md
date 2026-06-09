# Uruchomienie aplikacji

## Tryb deweloperski (zalecany)

```bash
cd korty
mvn spring-boot:run
```

Maven pobiera zależności (tylko przy pierwszym uruchomieniu), kompiluje projekt i startuje wbudowany serwer Tomcat. Aplikacja jest gotowa gdy w konsoli pojawi się:

```
Started TennisApplication in X.XXX seconds
```

Otwórz przeglądarkę: **http://localhost:8081** — aplikacja przekieruje na stronę logowania.

## Budowanie pliku JAR

```bash
mvn clean package
java -jar target/tennis-1.0.0.jar
```

Plik JAR zawiera wbudowany serwer — nie wymaga osobnej instalacji Tomcata.

## Zatrzymanie aplikacji

W terminalu, w którym działa aplikacja, naciśnij `Ctrl+C`.

## Dane aplikacji

Baza danych (H2) jest zapisywana do pliku w katalogu uruchomienia:

```
korty/
  data/
    tennis.mv.db    ← plik bazy danych
```

Dane są trwałe — przeżywają restarty aplikacji. Aby zresetować dane, usuń folder `data/`.

## Logowanie

Aplikacja wymaga zalogowania. Przy pierwszym uruchomieniu tworzone są konta startowe:

| Login | Hasło | Rola | Po zalogowaniu trafia na |
|-------|-------|------|--------------------------|
| `admin` | `admin123` | ADMIN | `/` (panel administratora) |
| `user` | `user123` | USER | `/reservations/calendar` (kalendarz) |

Nowi użytkownicy (rola USER) mogą zakładać konta samodzielnie pod **`/register`**.
Token JWT zapisywany jest w cookie HttpOnly `ACCESS_TOKEN` i jest ważny 24h (`app.jwt.expiration-ms`).
Wylogowanie czyści cookie.

> **Produkcja:** zmień `app.jwt.secret` w `application.properties` na długi, losowy ciąg
> (min. 32 znaki) oraz hasła kont startowych.

## Panel administracyjny bazy H2

Dostępny pod: **http://localhost:8081/h2-console** (po zalogowaniu)

Ustawienia połączenia:

| Pole | Wartość |
|------|---------|
| JDBC URL | `jdbc:h2:file:./data/tennis` |
| User Name | `sa` |
| Password | *(puste)* |

## Dane startowe

Przy pierwszym uruchomieniu aplikacja automatycznie dodaje 4 korty demonstracyjne:

| Nazwa | Nawierzchnia | Cena/h |
|-------|-------------|--------|
| Kort 1 | Mączka | 60 zł |
| Kort 2 | Twarda | 50 zł |
| Kort 3 | Trawa | 70 zł |
| Kort 4 (Hala) | Twarda (kryty) | 90 zł |

## Zmiana portu

Aby uruchomić aplikację na innym porcie, edytuj `src/main/resources/application.properties`:

```properties
server.port=9090
```

lub podaj przy starcie:

```bash
java -jar target/tennis-1.0.0.jar --server.port=9090
```
