# Zasady punktowania dla Sprintu #1

> **Uwaga:** Jeśli zespół nie wykona wszystkich **obowiązkowych** elementów z DoD (kolumna "Minimum" = Tak), **NIE otrzyma punktów za wartość biznesową**.
> Punkty w podkategoriach przyznawane są przyrostowo (np. spełnione 5.2 i 5.3 → suma punktów).
> Ocenie podlega cały inkrement (jeśli rozwijano istniejącą aplikację, punktem odniesienia jest jej stan początkowy).
> Jeśli wymagania minimum nie dało się spełnić (w ocenie prowadzącego), może on przyznać 0 pkt, co nie jest brane pod uwagę przy ocenie spełnienia DoD.

Suma punktów: **400** (zespół ≤ 4 os.) / **500** (zespół 5+ os.)

## Definition of Done (DoD)

| Nr | Wymaganie | Minimum? | Pkt (≤4 os.) | Pkt (5+) |
|----|-----------|:--------:|:------------:|:--------:|
| 1 | Kod pod kontrolą systemu wersji (GitHub), prowadzący ma do niego dostęp | **Tak** | 20 | 20 |
| 2 | Kod inkrementu oznaczony w repozytorium (tag = numer wersji) oraz odpowiednia wersja w `pom.xml` | **Tak** | 20 | 20 |
| 3 | Aplikacja buduje się automatycznie (kompilacja, stworzenie paczki do dystrybucji – np. jar) | **Tak** | 30 | 30 |
| 4 | **Ciągła integracja** | | | |
| 4.1 | Skonfigurowano środowisko CI, prowadzący ma dostęp (serwer CI reaguje na zmiany w repo i uruchamia budowanie) | **Tak** | 30 | 30 |
| 5 | **Dokumentacja kodu** (http://www.oracle.com/technetwork/articles/java/index-137868.html) | | | |
| 5.1 | Dokumentacja generuje się automatycznie podczas budowy oprogramowania | **Tak** | 10 | 10 |
| 5.2 | Co najmniej 1 klasa/interfejs ma pełną dokumentację techniczną* (javadoc itp.) | **Tak** | 30 | 30 |
| 5.3 | Co najmniej 3 klasy/interfejsy mają pełną dokumentację techniczną* | | 10 | 10 |
| 5.4 | Co najmniej 5 klas/interfejsów ma pełną dokumentację techniczną* | | – | 10 |
| 6 | Skonfigurowano narzędzie do zarządzania rejestrem produktu i sprintu, prowadzący ma dostęp (np. GitHub Issues, GitHub Projects, Trello) | **Tak** | 20 | 20 |
| 7 | **Analizowalność kodu (logowanie wykonania)** | | | |
| 7.1 | Użyto SLF4J do logowania na poziomie DEBUG i INFO | | 10 | 10 |
| 8 | **Diagram UML** | | | |
| 8.1 | Model klas (własnych; jeśli >10, to najważniejsze) jako diagram klas UML, umieszczony w repo lub na wiki projektu | | 40 | 40 |
| 8.2 | Diagram sekwencji przetwarzania wybranej operacji: od otrzymania żądania REST do zwrócenia wartości w kontrolerze REST | | – | 30 |
| 9 | **Wzorce projektowe** | | | |
| 9.1 | Użyto sugerowanego wzorca (patrz niżej) | **Tak** | 40 | 40 |

Sugerowane wzorce (9.1) wg projektu:
- TextTransformer – Dekorator (dynamiczne tworzenie obiektu transformującego)
- **Scenario Quality Checker – Wizytator (analiza scenariuszy i pod-scenariuszy)** ← nasz projekt
- Building Info – Kompozyt (struktura pomieszczeń; obliczenia powierzchni, kubatury, zużycia energii, mocy oświetlenia); funkcje raportujące mogą być Wizytatorem
- JSON tools – Dekorator (dynamiczne tworzenie wyjścia na bazie opcji, np. filtrowanie, minifikacja)
- SortingMadness – Strategia (algorytmy sortowania i zbieranie czasu wykonania)

\* **Pełna dokumentacja techniczna:** opis przeznaczenia klasy/interfejsu; opis wszystkich metod (innych niż get/set); opis przeznaczenia pól.

## Prowadzenie projektu

| Nr | Wymaganie | Pkt (≤4 os.) | Pkt (5+) |
|----|-----------|:------------:|:--------:|
| 1 | **Rejestr produktu** (Właściciel produktu = prowadzący) | | |
| 1.1 | Wprowadzono rejestr produktu do narzędzia zarządzania (np. Trello) | 20 | 20 |
| 1.2 | Uszeregowano rejestr produktu według ważności | 0 | 0 |
| 2 | **Rejestr sprintu** | | |
| 2.1 | Przeniesiono do rejestru sprintu elementy rej. produktu realizowane w sprincie | 10 | 10 |
| 2.2 | Dodano zadania do poszczególnych elementów rej. produktu realizowanych w sprincie | 30 | 30 |

## Wartość biznesowa (BV)

Liczona jako suma BV zaimplementowanych elementów rejestru produktu (patrz [product_backlog.md](product_backlog.md)).

| Nr | Inkrement zawiera elementy rejestru produktu o łącznej wartości | Pkt (≤4 os.) | Pkt (5+) |
|----|------|:------------:|:--------:|
| 1 | 2 BV | 50 | 50 |
| 2 | 4 BV | 30 | 30 |
| 3 | 5 BV | – | 30 |
| 4 | 6 BV | – | 30 |

(Punkty przyrostowe: np. 4 BV → 50 + 30 = 80 pkt.)

## Podsumowanie – minimum obowiązkowe (warunek punktów za BV)
1, 2, 3, 4.1, 5.1, 5.2, 6, 9.1
