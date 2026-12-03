# Product Backlog – Scenario Quality Checker (SQC)

Pracochłonność – kolumna pusta w oryginale (do oszacowania przez zespół).
Suma BV wszystkich elementów: **6,5**.

| # | Element rejestru produktu | Ważność | BV |
|---|---------------------------|:-------:|:--:|
| 1 | REST API – integracja narzędzia z innymi aplikacjami | 20 | 1 |
| 2 | Liczba kroków całego scenariusza (z pod-scenariuszami) | 15 | 1 |
| 3 | Liczba kroków zawierających słowa kluczowe | 12 | 1 |
| 4 | Kroki nie rozpoczynające się od aktora | 10 | 1 |
| 5 | Scenariusz jako tekst z numeracją kroków | 10 | 1,5 |
| 6 | Scenariusz z pod-scenariuszami do określonego poziomu | 10 | 1 |

---

## 1. REST API (Ważność 20, BV 1)
**Jako** twórca narzędzi dla analityków **mogę** korzystać z dostępnych funkcji zdalnie poprzez REST, **aby** móc zintegrować narzędzie z moimi innymi aplikacjami.

Kryteria akceptacji:
- Wejście w formacie JSON odpowiadające strukturze scenariusza (słowniki, listy)
- Wejście transformowane do postaci modelu obiektowego (Scenariusz, Krok, …)
- Wyjście w formacie JSON
- REST API umożliwia uruchomienie dowolnej aktualnie zaimplementowanej funkcji

## 2. Liczba kroków (Ważność 15, BV 1)
**Jako** analityk **mogę** sprawdzić ile kroków zawiera cały scenariusz (łącznie z pod-scenariuszami), **aby** ocenić jak bardzo jest skomplikowany.

Kryteria akceptacji:
- Scenariusz pusty → 0 kroków
- Liczba kroków scenariusza = liczba kroków scenariusza + liczba kroków we wszystkich jego bezpośrednich i pośrednich pod-scenariuszach

## 3. Liczba kroków ze słowami kluczowymi (Ważność 12, BV 1)
**Jako** analityk **mogę** sprawdzić ile kroków zawiera słowa kluczowe, **aby** dowiedzieć się jak wiele decyzji warunkowych znajduje się w scenariuszu.

Kryteria akceptacji:
- Każdy krok w strukturze zaczynający się od słowa kluczowego zwiększa wynik o jeden
- Scenariusz wolny od kroków zaczynających się od słów kluczowych daje wynik zero

(Słowa kluczowe: IF, ELSE, FOR EACH)

## 4. Kroki nie zaczynające się od aktora (Ważność 10, BV 1)
**Jako** analityk **mogę** sprawdzić, które kroki nie rozpoczynają się od aktora, który wykonuje czynność, **aby** móc poprawić błąd tego typu.

Kryteria akceptacji:
- Dla scenariusza, w którym wszystkie kroki rozpoczynają się od nazwy aktora (słowa kluczowe są ignorowane), wynikiem jest pusta lista
- Gdy któryś z kroków (na dowolnym poziomie zagłębienia) nie rozpoczyna się od aktora (pomijając słowa kluczowe), wszystkie takie kroki muszą zostać zwrócone w postaci listy

## 5. Scenariusz jako tekst z numeracją (Ważność 10, BV 1,5)
**Jako** analityk **mogę** pobrać scenariusz w postaci tekstu z numeracją kroków, **aby** móc włączyć go do dokumentacji.

Kryteria akceptacji:
- Każdy kolejny krok na danym poziomie ma numer zwiększany o jeden, zaczynając od jedynki, zakończony kropką (np. `1.` `2.` …)
- Numery na kolejnych poziomach zagnieżdżenia powstają przez skopiowanie numeru „rodzica” i nadanie numeracji na danym poziomie (np. `4.3.`)

## 6. Scenariusz do określonego poziomu (Ważność 10, BV 1)
**Jako** analityk **mogę** uzyskać scenariusz zawierający pod-scenariusze tylko do określonego poziomu, **aby** zaprezentować uproszczoną wersję wymagań.

Kryteria akceptacji:
- Wejście stanowi struktura scenariusza oraz liczba określająca poziom
- Przy poziomie = 1 zwracany jest tylko scenariusz najwyższego poziomu
- Przy poziomach > 1 zwracane są scenariusze do danego poziomu włącznie (np. poziom = 2 oznacza scenariusz na najwyższym poziomie oraz jego bezpośrednie pod-scenariusze)
