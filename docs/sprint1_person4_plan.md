# Plan działania – Osoba 4 (Sprint #1)

Zakres: **elementy 3 i 5 rejestru produktu + dokumentacja** (pracochłonność 6,5).
Źródła: [sprint1_plan.md](sprint1_plan.md), [sprint_backlog.md](sprint_backlog.md), [product_backlog.md](product_backlog.md), [sprint1_grading_rules.md](sprint1_grading_rules.md).

| # | Zadanie | Pkt pracochł. | Za co punkty w ocenie |
|---|---------|:---:|---|
| 1 | `maven-javadoc-plugin` w fazie `package` | 1 | DoD 5.1 (10 pkt, **minimum**) |
| 2 | `KeywordStepCountVisitor` + endpoint | 2 | BV elementu 3 (1 BV), DoD 9.1 |
| 3 | `NumberedTextVisitor` + endpoint | 2,5 | BV elementu 5 (1,5 BV), DoD 9.1 |
| 4 | README | 1 | dokumentacja dla prowadzącego i użytkowników API |
| – | Pełny Javadoc i logi we własnych klasach | w ramach zadań | DoD 5.2/5.3 (**minimum**), DoD 7.1 |

Twoje dwa elementy to **2,5 z 5,5 BV** całego sprintu, czyli największy udział w wartości biznesowej.

---

## Krok 0 – Spotkanie startowe (dzień 1). Dwie sprawy do załatwienia

### A. Hook „wyjścia z kroku” w interfejsie wizytatora (ważne dla zadania 3)
W planie `Step.accept(v)` wywołuje `v.visit(this)`, a potem `accept` na pod-krokach. Przy takim interfejsie wizytator **nie wie, kiedy kończy się poziom zagnieżdżenia**, więc nie da się poprawnie wygenerować numeracji `4.3.1.` → `5.`.

Zaproponuj Osobie 1 dodanie metody domyślnej (pozostałe wizytatory jej nie nadpisują, więc nic im nie zmienia):
```java
public interface ScenarioVisitor {
    void visit(Scenario scenario);
    void visit(Step step);
    /** Wywoływane po odwiedzeniu wszystkich pod-kroków danego kroku. */
    default void leave(Step step) { }
}

// Step.accept:
public void accept(ScenarioVisitor visitor) {
    visitor.visit(this);
    for (Step child : steps) child.accept(visitor);
    visitor.leave(this);
}
```
Z tego samego hooka skorzysta opcjonalny `LevelLimitVisitor` (Osoba 1).

### B. Wspólne rozpoznawanie słów kluczowych (z Osobą 3)
Ty zliczasz kroki ze słowami kluczowymi, a Osoba 3 musi je **pomijać** przy szukaniu aktora. Ustalcie jedną klasę, którą tworzysz Ty, bo Twój wizytator potrzebuje jej pierwszy:
```java
package pl.put.poznan.sqc.model;

public enum Keyword {
    IF("IF"), ELSE("ELSE"), FOR_EACH("FOR EACH");
    // static Optional<Keyword> detect(String stepText)
    // static String stripKeyword(String stepText)  // dla Osoby 3
}
```
Reguła dopasowania: tekst (po `trim()`) zaczyna się od słowa kluczowego, **po którym jest `:`, spacja albo koniec tekstu**. Dzięki temu `"IFFY coś"` nie jest liczone. Wielkość liter zgodnie z notacją: tylko wielkie litery.

---

## Krok 1 – `maven-javadoc-plugin` (faza 1, niezależne od reszty)
Gałąź: `feature/javadoc-plugin`. Zrób to **jako pierwsze**, bo to minimum DoD i nie zależy od niczyjego kodu.

W `pom.xml` w `<build><plugins>`:
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-javadoc-plugin</artifactId>
    <version>3.6.3</version>
    <configuration>
        <show>private</show>          <!-- dokumentacja obejmuje też prywatne pola -->
        <encoding>UTF-8</encoding>
        <docencoding>UTF-8</docencoding>
        <charset>UTF-8</charset>
    </configuration>
    <executions>
        <execution>
            <id>generate-javadoc</id>
            <phase>package</phase>
            <goals><goal>javadoc</goal></goals>
        </execution>
    </executions>
</plugin>
```
Sprawdzenie: `mvn package` → w `target/site/apidocs/index.html` jest dokumentacja.
- **Przekaż Osobie 2** ścieżkę `target/site/apidocs`, żeby CI wrzucał ją jako artefakt.
- `pom.xml` zmieniają też Osoby 1 (wersja) i 2, więc zrób mały PR i zmerguj szybko, żeby uniknąć konfliktów.

---

## Krok 2 – Element 3: liczba kroków ze słowami kluczowymi
Gałąź: `feature/keyword-step-count`. Możesz zacząć, gdy w `main` są `Scenario`, `Step` i `ScenarioVisitor` (Osoba 1).

**Kryteria akceptacji:**
- każdy krok w strukturze zaczynający się od słowa kluczowego zwiększa wynik o 1;
- scenariusz bez takich kroków daje 0.

**Implementacja** (`pl.put.poznan.sqc.visitor.KeywordStepCountVisitor`):
- pole `int count`;
- `visit(Scenario)` nic nie robi;
- `visit(Step)`: jeśli `Keyword.detect(step.getText())` jest niepuste, to `count++`;
- `getResult()` zwraca `count`.

Pod-kroki odwiedza `accept`, więc wizytator nie musi sam schodzić w głąb.

**Endpoint** (metoda w `ScenarioController` Osoby 2, dodana po zmergowaniu szkieletu kontrolera):
```
POST /api/scenario/keyword-step-count
→ 200 {"keywordStepCount": 2}
```

---

## Krok 3 – Element 5: tekst z numeracją kroków
Gałąź: `feature/numbered-text`. Wymaga hooka `leave` z kroku 0A.

**Kryteria akceptacji:**
- kolejne kroki na danym poziomie mają numery zwiększane o 1, od 1, zakończone kropką (`1.` `2.` …);
- na poziomach zagnieżdżenia numer powstaje z numeru rodzica + numeracja na danym poziomie (`4.3.`).

**Algorytm** (stos liczników):
- start: stos = `[0]`;
- `visit(Scenario)`: dopisz nagłówek (tytuł, aktorzy, aktor systemowy) i pustą linię;
- `visit(Step)`: zwiększ licznik na szczycie stosu. Numer = elementy stosu złączone kropką + `.`. Dopisz wcięcie (2 spacje × (rozmiar stosu − 1)) + numer + spacja + tekst kroku. Na koniec `push(0)`;
- `leave(Step)`: `pop()`.

**Endpoint:**
```
POST /api/scenario/numbered-text
→ 200 {"numberedText": "Tytuł: Dodanie książki\n..."}
```

**Oczekiwany wynik dla przykładu z notacji** (scenariusz „Dodanie książki”):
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
Dla tego samego scenariusza **keyword-step-count = 2** (`IF`, `FOR EACH`).

---

## Krok 4 – README (szkic w fazie 1–2, finał po zmergowaniu endpointów)
Gałąź: `docs/readme`. Sekcje:
1. **Scenario Quality Checker (SQC)** – opis projektu (tekst z opisu przedmiotu).
2. **Notacja scenariuszy** – reguły (nagłówek z tytułem i aktorami, kroki, pod-scenariusze, słowa kluczowe IF / ELSE / FOR EACH) + przykład „Dodanie książki”.
3. **Format JSON wejścia** – z [sprint1_plan.md](sprint1_plan.md#2-decyzje-techniczne-do-uzgodnienia-na-starcie-dzień-1), z odnośnikiem do `docs/examples/`.
4. **REST API** – tabela endpointów z przykładowym żądaniem `curl` i odpowiedzią. Pod Windows: `curl.exe -X POST -H "Content-Type: application/json" --data "@docs/examples/<plik>.json" http://localhost:8080/api/scenario/keyword-step-count`.
5. **Budowanie i uruchomienie** – `mvn package`, `java -jar target/<artifact>-1.0.0.jar`, gdzie jest Javadoc.
6. **Dokumentacja projektu** – linki do `docs/` (plan, backlogi, diagram UML).

Nazwę jar i ścieżki uzgodnij z Osobą 1 (`artifactId`, wersja) i Osobą 2 (endpointy).

---

## Javadoc i logi we własnych klasach (podczas kroków 2–3, nie na końcu)
Pełna dokumentacja = **opis klasy + opis wszystkich metod poza get/set + opis pól**. Twoje klasy: `Keyword`, `KeywordStepCountVisitor`, `NumberedTextVisitor`, czyli same zapewniają ≥ 3 klasy wymagane przez DoD 5.3.

```java
/**
 * Wizytator zliczający kroki scenariusza rozpoczynające się od słowa kluczowego
 * (IF, ELSE, FOR EACH) na wszystkich poziomach zagnieżdżenia.
 */
public class KeywordStepCountVisitor implements ScenarioVisitor {
    /** Logger klasy. */
    private static final Logger logger = LoggerFactory.getLogger(KeywordStepCountVisitor.class);
    /** Liczba dotychczas znalezionych kroków ze słowem kluczowym. */
    private int count;

    /**
     * Zwiększa licznik, jeśli krok zaczyna się od słowa kluczowego.
     * @param step odwiedzany krok
     */
    @Override
    public void visit(Step step) { ... }
}
```
Logi (konfigurację SLF4J robi Osoba 3): w wizytatorach `logger.debug(...)` przy każdym dopasowaniu lub numerowanym kroku, `logger.info(...)` z wynikiem końcowym.

---

## Kolejność i zależności

| Faza | Co robisz | Czekasz na |
|------|-----------|------------|
| 0 | Spotkanie: hook `leave`, klasa `Keyword` | – |
| 1 | Krok 1 (javadoc plugin) → PR; szkic README (sekcje 1–3) | – |
| 1/2 | Krok 2 (`Keyword` + `KeywordStepCountVisitor`) | model + interfejs (Os. 1) |
| 2 | Krok 3 (`NumberedTextVisitor`); podpięcie obu endpointów | hook `leave` (Os. 1), kontroler (Os. 2) |
| 3 | README sekcje 4–6, ręczna weryfikacja, Javadoc, review PR innych | endpointy wszystkich, przykłady JSON (Os. 2) |

**GitHub Projects:** przesuwaj swoje karty (To do → In progress → Done). W opisie PR wpisuj `Closes #<nr issue>`.

## Moja checklista „gotowe”
- [ ] `mvn package` generuje `target/site/apidocs` (DoD 5.1)
- [ ] `Keyword` + `KeywordStepCountVisitor` + endpoint; przykład „Dodanie książki” → 2, scenariusz bez słów kluczowych → 0, pusty → 0
- [ ] `NumberedTextVisitor` + endpoint; wynik dla przykładu jak w kroku 3
- [ ] Wszystkie moje klasy mają pełny Javadoc (klasa, metody, pola)
- [ ] Logi DEBUG/INFO w moich wizytatorach
- [ ] README kompletny, komendy z README działają po `java -jar`
- [ ] PR-y zmergowane, CI zielone, karty w GitHub Projects w „Done”
