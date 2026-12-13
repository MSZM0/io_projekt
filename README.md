# Scenario Quality Checker (SQC)

Dla analityków dokumentujących wymagania funkcjonalne za pomocą scenariuszy nasza aplikacja SQC dostarczy informacji ilościowych oraz umożliwi wykrywanie problemów w wymaganiach funkcjonalnych zapisanych w postaci scenariuszy. Aplikacja będzie dostępna poprzez GUI, a także jako zdalne API, dzięki czemu można ją zintegrować z istniejącymi narzędziami.

## Notacja scenariuszy

- Scenariusz zawiera nagłówek określający jego tytuł i aktorów (zewnętrznych oraz systemowego).
- Scenariusz składa się z kroków (każdy krok zawiera tekst).
- Kroki mogą zawierać pod-scenariusze (dowolny poziom zagłębień).
- Kroki mogą się zaczynać od słów kluczowych: `IF`, `ELSE`, `FOR EACH`.

### Przykład

**Tytuł:** Dodanie książki  
**Aktorzy:** Bibliotekarz  
**Aktor systemowy:** System

- Bibliotekarz wybiera opcje dodania nowej pozycji książkowej
- Wyświetla się formularz.
- Bibliotekarz podaje dane książki.
- IF: Bibliotekarz pragnie dodać egzemplarze książki
  - Bibliotekarz wybiera opcję definiowania egzemplarzy
  - System prezentuje zdefiniowane egzemplarze
  - FOR EACH egzemplarz:
    - Bibliotekarz wybiera opcję dodania egzemplarza
    - System prosi o podanie danych egzemplarza
    - Bibliotekarz podaje dane egzemplarza i zatwierdza.
    - System informuje o poprawnym dodaniu egzemplarza i prezentuje zaktualizowaną listę egzemplarzy.
- Bibliotekarz zatwierdza dodanie książki.
- System informuje o poprawnym dodaniu książki.

## Format JSON wejścia

Scenariusz przesyłany do REST API ma postać obiektu JSON:

| Pole | Typ | Opis |
|------|-----|------|
| `title` | tekst | tytuł scenariusza |
| `actors` | lista tekstów | aktorzy zewnętrzni |
| `systemActor` | tekst | aktor systemowy |
| `steps` | lista kroków | kroki najwyższego poziomu |

Każdy krok to obiekt z polem `text` (treść kroku) i opcjonalnym polem `steps` (pod-kroki, dowolnie zagnieżdżone). Słowo kluczowe zapisuje się na początku tekstu kroku, np. `"IF: ..."`, `"ELSE: ..."`, `"FOR EACH ...:"`.

Powyższy przykład w formacie JSON:

```json
{
  "title": "Dodanie książki",
  "actors": ["Bibliotekarz"],
  "systemActor": "System",
  "steps": [
    { "text": "Bibliotekarz wybiera opcje dodania nowej pozycji książkowej" },
    { "text": "Wyświetla się formularz." },
    { "text": "Bibliotekarz podaje dane książki." },
    {
      "text": "IF: Bibliotekarz pragnie dodać egzemplarze książki",
      "steps": [
        { "text": "Bibliotekarz wybiera opcję definiowania egzemplarzy" },
        { "text": "System prezentuje zdefiniowane egzemplarze" },
        {
          "text": "FOR EACH egzemplarz:",
          "steps": [
            { "text": "Bibliotekarz wybiera opcję dodania egzemplarza" },
            { "text": "System prosi o podanie danych egzemplarza" },
            { "text": "Bibliotekarz podaje dane egzemplarza i zatwierdza." },
            { "text": "System informuje o poprawnym dodaniu egzemplarza i prezentuje zaktualizowaną listę egzemplarzy." }
          ]
        }
      ]
    },
    { "text": "Bibliotekarz zatwierdza dodanie książki." },
    { "text": "System informuje o poprawnym dodaniu książki." }
  ]
}
```

Gotowy plik z tym przykładem: [docs/examples/dodanie-ksiazki.json](docs/examples/dodanie-ksiazki.json).

## REST API

Wszystkie endpointy przyjmują scenariusz w formacie JSON (metoda `POST`, nagłówek `Content-Type: application/json`) i zwracają wynik w formacie JSON. Domyślny adres: `http://localhost:8080`.

| Endpoint | Funkcja | Przykładowa odpowiedź (dla „Dodanie książki”) |
|----------|---------|-----------------------------------------------|
| `POST /api/scenario/step-count` | liczba wszystkich kroków, łącznie z pod-scenariuszami | `{"stepCount": 13}` |
| `POST /api/scenario/keyword-step-count` | liczba kroków zaczynających się od `IF`, `ELSE` lub `FOR EACH` | `{"keywordStepCount": 2}` |
| `POST /api/scenario/steps-without-actor` | lista kroków, które nie zaczynają się od aktora (słowa kluczowe są pomijane) | `{"stepsWithoutActor": ["Wyświetla się formularz."]}` |
| `POST /api/scenario/numbered-text` | scenariusz jako tekst z numeracją kroków | `{"numberedText": "Tytuł: Dodanie książki\n..."}` |

### Przykładowe wywołania

Polecenia uruchamiaj z katalogu głównego projektu, przy uruchomionej aplikacji. W PowerShell używaj `curl.exe`.

#### Liczba kroków

```
curl.exe -X POST -H "Content-Type: application/json" --data-binary "@docs/examples/dodanie-ksiazki.json" http://localhost:8080/api/scenario/step-count
```

#### Liczba kroków ze słowami kluczowymi IF / ELSE / FOR EACH

```
curl.exe -X POST -H "Content-Type: application/json" --data-binary "@docs/examples/dodanie-ksiazki.json" http://localhost:8080/api/scenario/keyword-step-count
```

#### Kroki, które nie zaczynają się od aktora

```
curl.exe -X POST -H "Content-Type: application/json" --data-binary "@docs/examples/dodanie-ksiazki.json" http://localhost:8080/api/scenario/steps-without-actor
```

#### Scenariusz jako tekst z numeracją kroków

```
curl.exe -X POST -H "Content-Type: application/json" --data-binary "@docs/examples/dodanie-ksiazki.json" http://localhost:8080/api/scenario/numbered-text
```

Pole `numberedText` dla przykładu „Dodanie książki” zawiera:

```
Tytuł: Dodanie książki
Aktorzy: Bibliotekarz
Aktor systemowy: System

1. Bibliotekarz wybiera opcje dodania nowej pozycji książkowej
2. Wyświetla się formularz.
3. Bibliotekarz podaje dane książki.
4. IF: Bibliotekarz pragnie dodać egzemplarze książki
  4.1. Bibliotekarz wybiera opcję definiowania egzemplarzy
  4.2. System prezentuje zdefiniowane egzemplarze
  4.3. FOR EACH egzemplarz:
    4.3.1. Bibliotekarz wybiera opcję dodania egzemplarza
    4.3.2. System prosi o podanie danych egzemplarza
    4.3.3. Bibliotekarz podaje dane egzemplarza i zatwierdza.
    4.3.4. System informuje o poprawnym dodaniu egzemplarza i prezentuje zaktualizowaną listę egzemplarzy.
5. Bibliotekarz zatwierdza dodanie książki.
6. System informuje o poprawnym dodaniu książki.
```

#### Błędne żądanie (400 Bad Request)

Błędny JSON w treści żądania kończy się odpowiedzią `400 Bad Request` (flaga `-i` pokazuje status odpowiedzi):

```
curl.exe -i -X POST -H "Content-Type: application/json" -d "{zly json" http://localhost:8080/api/scenario/step-count
```

## Budowanie i uruchomienie

Wymagania: JDK 11 lub nowszy, Maven.

```
mvn clean package
java -jar target/scenario-quality-checker-1.0.0.jar
```

`mvn clean package` kompiluje projekt, tworzy plik jar w katalogu `target/` (nazwa zależy od `artifactId` i wersji w `pom.xml`) oraz generuje dokumentację Javadoc w `target/site/apidocs/index.html`.

## Dokumentacja projektu

- [Rejestr produktu](docs/product_backlog.md)
- [Rejestr sprintu #1](docs/sprint_backlog.md)
- [Plan Sprintu #1](docs/sprint1_plan.md)
- [Zasady oceniania Sprintu #1](docs/sprint1_grading_rules.md)
