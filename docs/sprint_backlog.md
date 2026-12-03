# Sprint Backlog – Sprint #1

**Cel Sprintu:** Udostępnić przez REST API analizę scenariuszy (liczba kroków, liczba kroków ze słowami kluczowymi, kroki bez aktora, tekst z numeracją) opartą na wzorcu Wizytator, spełniając Definition of Done.

Osoby: **O1** – architektura/model, **O2** – REST/JSON/CI, **O3** – funkcje 2 i 4 + zarządzanie projektem, **O4** – funkcje 3 i 5 + dokumentacja.

## Elementy rejestru produktu

| Element rejestru produktu | Zadania | Pracochłonność | Osoba |
|---------------------------|---------|:--------------:|:-----:|
| **Jako twórca narzędzi dla analityków mogę korzystać z dostępnych funkcji zdalnie poprzez REST, aby móc zintegrować narzędzie z moimi innymi aplikacjami** (BV 1) | | | |
| | Model obiektowy `Scenario`, `Step` (tytuł, aktorzy, aktor systemowy, kroki, pod-kroki) z metodami `accept(visitor)` | 2 | O1 |
| | Interfejs `ScenarioVisitor` (wzorzec Wizytator) i rekurencyjne przechodzenie struktury scenariusza | 1,5 | O1 |
| | Mapowanie wejściowego JSON na model obiektowy i wyniku z powrotem do JSON (Jackson) + przykładowe pliki JSON w `docs/examples/` | 2 | O2 |
| | Konfiguracja Spring Boot: zmiana pakietów na `pl.put.poznan.sqc`, usunięcie przykładu TextTransformer, `application.properties` | 1 | O2 |
| | `ScenarioController` – bazowe endpointy REST i obsługa błędnego wejścia (HTTP 400) | 1,5 | O2 |
| **Jako analityk mogę sprawdzić ile kroków zawiera cały scenariusz (łącznie z pod-scenariuszami), aby ocenić jak bardzo jest skomplikowany** (BV 1) | | | |
| | `StepCountVisitor` – zliczanie kroków na wszystkich poziomach zagnieżdżenia (scenariusz pusty → 0) | 1,5 | O3 |
| | Endpoint `POST /api/scenario/step-count` | 0,5 | O3 |
| **Jako analityk mogę sprawdzić ile kroków zawiera słowa kluczowe, aby dowiedzieć się jak wiele decyzji warunkowych znajduje się w scenariuszu** (BV 1) | | | |
| | `KeywordStepCountVisitor` – zliczanie kroków zaczynających się od IF / ELSE / FOR EACH na dowolnym poziomie | 1,5 | O4 |
| | Endpoint `POST /api/scenario/keyword-step-count` | 0,5 | O4 |
| **Jako analityk mogę sprawdzić, które kroki nie rozpoczynają się od aktora, który wykonuje czynność, aby móc poprawić błąd tego typu** (BV 1) | | | |
| | `StepsWithoutActorVisitor` – wykrywanie kroków bez aktora na początku (pomijając słowa kluczowe, uwzględniając aktora systemowego, dowolne zagnieżdżenie) | 2 | O3 |
| | Endpoint `POST /api/scenario/steps-without-actor` zwracający listę kroków | 0,5 | O3 |
| **Jako analityk mogę pobrać scenariusz w postaci tekstu z numeracją kroków, aby móc włączyć go do dokumentacji** (BV 1,5) | | | |
| | `NumberedTextVisitor` – generowanie tekstu z numeracją hierarchiczną (`1.`, `2.`, `4.3.` …) | 2 | O4 |
| | Endpoint `POST /api/scenario/numbered-text` | 0,5 | O4 |

**Suma BV elementów sprintu: 5,5**

## Zadania techniczne (Definition of Done)

| Element DoD | Zadania | Pracochłonność | Osoba |
|-------------|---------|:--------------:|:-----:|
| **Repozytorium i wersjonowanie (DoD 1, 2)** | | | |
| | `.gitignore` (target/, .idea/, .DS_Store), usunięcie tych plików z repo, dostęp prowadzącego | 0,5 | O1 |
| | `groupId`/`artifactId`/wersja `1.0.0` w `pom.xml`, tag `v1.0.0`, końcowa weryfikacja DoD | 1 | O1 |
| **Budowanie i CI (DoD 3, 4.1)** | | | |
| | Budowanie jar przez `mvn package` i weryfikacja `java -jar` | 0,5 | O2 |
| | GitHub Actions: `mvn -B verify` na push/PR, artefakty jar i Javadoc | 1,5 | O2 |
| **Dokumentacja (DoD 5)** | | | |
| | `maven-javadoc-plugin` generujący dokumentację podczas `mvn package` | 1 | O4 |
| | Pełny Javadoc własnych klas (każda osoba dla swoich klas) | w ramach zadań | wszyscy |
| | README: opis, notacja scenariuszy, format JSON, endpointy, uruchomienie | 1 | O4 |
| **Zarządzanie projektem (DoD 6, Prowadzenie 1–2)** | | | |
| | GitHub Projects: rejestr produktu (uszeregowany), rejestr sprintu, zadania, dostęp prowadzącego | 1,5 | O3 |
| **Logowanie (DoD 7.1)** | | | |
| | Konfiguracja SLF4J, logi INFO (żądanie/wynik) i DEBUG (szczegóły) w kontrolerze i wizytatorach | 0,5 | O3 |
| **UML (DoD 8.1)** | | | |
| | Diagram klas UML w `docs/uml/` | 1,5 | O1 |

## Podsumowanie obciążenia

| Osoba | Pracochłonność |
|:-----:|:--------------:|
| O1 | 6,5 |
| O2 | 6,5 |
| O3 | 6,5 |
| O4 | 6,5 |

*Opcjonalnie (jeśli starczy czasu): element „scenariusz do określonego poziomu” (BV 1) – `LevelLimitVisitor` + endpoint, O1.*
