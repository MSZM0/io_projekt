# Plan rozwoju projektu – Sprint #1 (SQC, zespół 4-osobowy)

Cel punktowy: **350–400 pkt** (maksimum dla zespołu ≤ 4 os. to 400).
Źródła: [sprint1_zasady_oceniania.md](sprint1_zasady_oceniania.md), [product_backlog.md](product_backlog.md), [sprint_backlog.md](sprint_backlog.md).

## 1. Bilans punktów

| Obszar | Co robimy | Pkt |
|--------|-----------|----:|
| DoD 1, 2, 3 | GitHub + dostęp prowadzącego, tag wersji = wersja w `pom.xml`, budowanie jar przez Maven | 70 |
| DoD 4.1 | CI: GitHub Actions (`mvn verify` przy każdym push / PR) | 30 |
| DoD 5.1–5.3 | Javadoc generowany przy `mvn package`; pełny Javadoc **wszystkich** własnych klas (wymagane ≥ 3) | 50 |
| DoD 6 | GitHub Projects (rejestr produktu + sprintu), dostęp prowadzącego | 20 |
| DoD 7.1 | SLF4J: logi INFO i DEBUG | 10 |
| DoD 8.1 | Diagram klas UML w repozytorium | 40 |
| DoD 9.1 | Wzorzec **Wizytator** do analizy scenariuszy i pod-scenariuszy | 40 |
| Prowadzenie 1.1, 1.2 | Rejestr produktu w GitHub Projects, uszeregowany wg ważności | 20 |
| Prowadzenie 2.1, 2.2 | Rejestr sprintu + zadania do każdego elementu | 40 |
| BV | Elementy 1–5 rejestru produktu = **5,5 BV** (wymagane 4 BV → 50 + 30) | 80 |
| **Razem** | | **400** |

**Zapas bezpieczeństwa:** do 80 pkt za BV wystarczą 4 BV, a realizujemy 5,5 BV, więc odrzucenie jednego elementu nadal daje pełne punkty. Element 6 (poziomy zagnieżdżenia) jest opcjonalny, na wypadek wolnego czasu.

**Krytyczne:** bez kompletu minimum DoD (1, 2, 3, 4.1, 5.1, 5.2, 6, 9.1) przepada **całe** 80 pkt za BV. Te punkty sprawdzamy przed oddaniem (checklista w sekcji 6).

## 2. Decyzje techniczne (do uzgodnienia na starcie, dzień 1)

**Pakiety** – zmiana `pl.put.poznan.transformer` na `pl.put.poznan.sqc`:
- `sqc.model` – `Scenario`, `Step` (model obiektowy, metody `accept(visitor)`)
- `sqc.visitor` – `ScenarioVisitor` (interfejs) + implementacje dla każdej funkcji
- `sqc.rest` – `ScenarioController`, obsługa błędów
- `sqc.app` – klasa startowa Spring Boot

Przykład TextTransformer usuwamy.

**Wzorzec Wizytator:**
```java
interface ScenarioVisitor {
    void visit(Scenario scenario);
    void visit(Step step);
}
// Scenario.accept(v): v.visit(this), następnie accept na każdym kroku
// Step.accept(v):     v.visit(this), następnie accept na każdym pod-kroku
```
Każda funkcja to osobny wizytator: `StepCountVisitor`, `KeywordStepCountVisitor`, `StepsWithoutActorVisitor`, `NumberedTextVisitor` oraz opcjonalnie `LevelLimitVisitor`.

**Format JSON wejścia** (umieszczamy go też w README):
```json
{
  "title": "Dodanie książki",
  "actors": ["Bibliotekarz"],
  "systemActor": "System",
  "steps": [
    { "text": "Bibliotekarz wybiera opcje dodania nowej pozycji książkowej" },
    { "text": "IF: Bibliotekarz pragnie dodać egzemplarze książki",
      "steps": [
        { "text": "Bibliotekarz wybiera opcję definiowania egzemplarzy" },
        { "text": "FOR EACH egzemplarz:", "steps": [ { "text": "..." } ] }
      ] }
  ]
}
```
Słowa kluczowe: `IF`, `ELSE`, `FOR EACH` na początku tekstu kroku (z dwukropkiem lub bez).

**Endpointy REST** (`POST`, body = scenariusz w JSON, wynik w JSON):

| Endpoint | Funkcja | Element backlogu |
|----------|---------|:---:|
| `/api/scenario/step-count` | liczba wszystkich kroków | 2 |
| `/api/scenario/keyword-step-count` | liczba kroków ze słowami kluczowymi | 3 |
| `/api/scenario/steps-without-actor` | lista kroków bez aktora | 4 |
| `/api/scenario/numbered-text` | tekst z numeracją `1.`, `1.1.` … | 5 |
| `/api/scenario/limit-level?level=N` | scenariusz do poziomu N (opcjonalnie) | 6 |

**Sposób pracy:** gałęzie `feature/<nazwa>` i Pull Request do `main` z review jednej osoby. CI musi być zielone przed merge. Każda osoba pisze Javadoc i logi do **swoich** klas od razu, a nie na końcu.

## 3. Podział pracy

Rozkład pracochłonności (punkty względne, w skali jak w sprint backlogu) jest wyrównany do **6,5 na osobę**. Osoby 1 i 2 mają trudniejsze zadania architektoniczne i infrastrukturalne, osoby 3 i 4 zadania algorytmiczne plus zadania DoD. Testy jednostkowe nie wchodzą w zakres Sprintu #1 (będą w Sprincie #2). Poprawność funkcji sprawdzamy ręcznie przez REST (curl/Postman) na przykładowych plikach JSON.

### Osoba 1 – Architektura i model (6,5)
- Model obiektowy `Scenario`, `Step` + metody `accept` (2)
- Interfejs `ScenarioVisitor` i mechanizm przechodzenia struktury (1,5)
- Porządki w repo: `.gitignore` (target/, .idea/, .DS_Store), usunięcie ich z gita, dostęp prowadzącego do repo (0,5)
- Diagram klas UML (PlantUML → `docs/uml/class-diagram.puml` + PNG) (1,5)
- Wydanie: `groupId/artifactId/version` w `pom.xml` (`1.0.0`), tag `v1.0.0`, końcowa checklista DoD (1)
- *Opcjonalnie:* element 6 – `LevelLimitVisitor`

### Osoba 2 – REST, JSON, CI (6,5)
- Mapowanie JSON ↔ model (Jackson), przykładowe pliki JSON w `docs/examples/` (2)
- Konfiguracja Spring: zmiana pakietów, usunięcie TextTransformer, `application.properties` (1)
- `ScenarioController` z endpointami i obsługą błędnego JSON (HTTP 400) (1,5)
- Budowanie jar (`mvn package`) i weryfikacja uruchomienia `java -jar` (0,5)
- CI: `.github/workflows/ci.yml` (JDK 11, `mvn -B verify`, upload jar i Javadoc jako artefakty) (1,5)

### Osoba 3 – Funkcje: elementy 2 i 4 + zarządzanie projektem (6,5)
- `StepCountVisitor` + endpoint (2)
- `StepsWithoutActorVisitor` (pomijanie słów kluczowych, aktorzy + aktor systemowy, dowolne zagnieżdżenie) + endpoint (2,5)
- GitHub Projects: rejestr produktu (6 issues z kryteriami akceptacji, uszeregowane wg ważności), rejestr sprintu, zadania, dostęp prowadzącego (1,5)
- Konfiguracja logowania SLF4J (INFO/DEBUG) + logi w kontrolerze i wizytatorach (0,5)

### Osoba 4 – Funkcje: elementy 3 i 5 + dokumentacja (6,5)
- `KeywordStepCountVisitor` + endpoint (2)
- `NumberedTextVisitor` (numeracja `1.`, `4.3.` …) + endpoint (2,5)
- `maven-javadoc-plugin` podpięty pod fazę `package` (DoD 5.1) (1)
- README: opis SQC, notacja scenariuszy z przykładem, format JSON, lista endpointów, jak zbudować i uruchomić (1)

## 4. Harmonogram

| Faza | Kiedy | Co | Kto |
|------|-------|----|-----|
| 0. Start | dzień 1–2 | Spotkanie: uzgodnienie JSON, nazw klas, interfejsu wizytatora. Repo i `.gitignore` (Os. 1), GitHub Projects (Os. 3), szkic CI (Os. 2) | wszyscy |
| 1. Fundament | do ~30% sprintu | Model + `ScenarioVisitor` (Os. 1) – **blokuje resztę, więc robimy to pierwsze**. Spring + JSON + kontroler (Os. 2), plugin Javadoc (Os. 4), konfiguracja SLF4J (Os. 3) | wszyscy |
| 2. Funkcje | środek sprintu | Wizytatory elementów 2–5 + endpointy (Os. 3, 4), README (Os. 4), UML (Os. 1) | wszyscy |
| 3. Domknięcie | ostatnie dni | Ręczne sprawdzenie endpointów na przykładowych JSON, uzupełnienie Javadoc, logi INFO/DEBUG, zielone CI, wersja + tag, checklista DoD | wszyscy, Os. 1 koordynuje |

Osoby 3 i 4 mogą zacząć wizytatory zaraz po fazie 0: wystarczy uzgodniony interfejs `ScenarioVisitor`, nie trzeba czekać na REST.

## 5. Ryzyka

| Ryzyko | Zapobieganie |
|--------|--------------|
| Prowadzący nie ma dostępu do repo / CI / tablicy (utrata minimum DoD) | Dodać od razu w fazie 0, sprawdzić linkami |
| Tag ≠ wersja w `pom.xml` | Ustawić `1.0.0` w pom **przed** tagiem `v1.0.0` na commicie końcowym |
| Za mało udokumentowanych klas | Javadoc w każdym PR (review sprawdza); docelowo wszystkie klasy |
| Opóźnienie modelu blokuje innych | Interfejs ustalony w fazie 0, model jako pierwszy PR |
| Element BV odrzucony | Zapas 1,5 BV (5,5 zamiast 4) |

## 6. Checklista przed oddaniem

- [ ] Repo na GitHub, prowadzący ma dostęp (DoD 1)
- [ ] `pom.xml` w wersji `1.0.0` + tag `v1.0.0` (DoD 2)
- [ ] `mvn package` tworzy jar, aplikacja startuje (DoD 3)
- [ ] CI uruchamia się na push i jest zielone, prowadzący widzi Actions (DoD 4.1)
- [ ] `mvn package` generuje Javadoc (DoD 5.1)
- [ ] ≥ 3 klasy z pełnym Javadoc: klasa, wszystkie metody poza get/set, pola (DoD 5.2, 5.3)
- [ ] GitHub Projects: rejestr produktu uszeregowany, sprint backlog, zadania; dostęp prowadzącego (DoD 6, Prowadzenie 1–2)
- [ ] Logi SLF4J na poziomie INFO i DEBUG (DoD 7.1)
- [ ] Diagram klas UML w repo (DoD 8.1)
- [ ] Wizytator użyty we wszystkich funkcjach analizy (DoD 9.1)
- [ ] Elementy 1–5 działają przez REST, sprawdzone ręcznie na przykładowych JSON z `docs/examples/` (BV)
