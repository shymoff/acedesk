# Wymagania systemowe

## Środowisko uruchomieniowe

| Zależność | Minimalna wersja | Uwagi |
|-----------|-----------------|-------|
| Java (JDK) | 17 | Testowano na JDK 21 i 24 |
| Apache Maven | 3.6+ | Wymagany do budowania |
| System operacyjny | Windows / Linux / macOS | Brak ograniczeń |
| RAM | 256 MB | Zalecane 512 MB+ |
| Przeglądarka | Chrome / Firefox / Edge | Dowolna nowsza przeglądarka |

## Weryfikacja wymagań

```bash
java -version
# java version "21.0.x" lub nowszy

mvn -version
# Apache Maven 3.x.x
```

## Zależności Maven (pobierane automatycznie)

| Biblioteka | Wersja | Cel |
|------------|--------|-----|
| spring-boot-starter-web | 3.2.5 | Serwer HTTP, MVC |
| spring-boot-starter-data-jpa | 3.2.5 | Dostęp do bazy danych |
| spring-boot-starter-thymeleaf | 3.2.5 | Szablony HTML |
| spring-boot-starter-validation | 3.2.5 | Walidacja danych |
| spring-boot-starter-security | 3.2.5 | Uwierzytelnianie i autoryzacja |
| thymeleaf-extras-springsecurity6 | 3.2.5 | Tagi `sec:` w szablonach (role w widokach) |
| jjwt (api/impl/jackson) | 0.12.6 | Generowanie i walidacja tokenów JWT |
| h2database | 2.2.x | Wbudowana baza danych |

Wszystkie zależności są pobierane automatycznie przez Maven z repozytorium Maven Central przy pierwszym uruchomieniu.
