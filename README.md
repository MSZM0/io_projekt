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
