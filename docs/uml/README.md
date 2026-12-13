# Diagram klas UML – Scenario Quality Checker

Model klas aplikacji (Sprint #1, wersja 1.0.0). Analiza scenariuszy i pod-scenariuszy jest zrealizowana wzorcem **Wizytator**:
każda funkcja analizy to osobna implementacja interfejsu `ScenarioVisitor`, a przechodzeniem struktury zajmują się metody `accept` w klasach modelu.

- `Scenario.accept(visitor)` wywołuje `visit(scenario)`, a następnie `accept` na każdym kroku.
- `Step.accept(visitor)` wywołuje `visit(step)`, `accept` na pod-krokach i na końcu `leave(step)` (domyślnie pusta metoda).

Źródło diagramu w notacji PlantUML: [class-diagram.puml](class-diagram.puml). Poniższa wersja Mermaid jest wyświetlana bezpośrednio na GitHubie.

```mermaid
classDiagram
    direction TB

    namespace app {
        class ScenarioQualityCheckerApplication {
            <<SpringBootApplication>>
            +main(String[] args)$ void
        }
    }

    namespace rest {
        class ScenarioController {
            <<RestController>>
            -Logger logger$
            +stepCount(Scenario scenario) Map~String, Integer~
            +keywordStepCount(Scenario scenario) Map~String, Integer~
            +stepsWithoutActor(Scenario scenario) Map~String, List~String~~
            +numberedText(Scenario scenario) Map~String, String~
            +limitLevel(Scenario scenario, int level) Scenario
        }
        class ScenarioRestExceptionHandler {
            <<RestControllerAdvice>>
            +handleUnreadableRequestBody(HttpMessageNotReadableException exception) Map~String, String~
        }
    }

    namespace model {
        class Scenario {
            -String title
            -List~String~ actors
            -String systemActor
            -List~Step~ steps
            +accept(ScenarioVisitor visitor) void
        }
        class Step {
            -String text
            -List~Step~ steps
            +Step(String text)
            +Step(String text, List~Step~ steps)
            +accept(ScenarioVisitor visitor) void
        }
        class Keyword {
            <<enumeration>>
            IF
            ELSE
            FOR_EACH
            -String text
            +detect(String stepText)$ Optional~Keyword~
            +stripKeyword(String stepText)$ String
        }
    }

    namespace visitor {
        class ScenarioVisitor {
            <<interface>>
            +visit(Scenario scenario) void
            +visit(Step step) void
            +leave(Step step) void
        }
        class StepCountVisitor {
            -int stepCount
            +getStepCount() int
        }
        class KeywordStepCountVisitor {
            -int keywordStepCount
            +getKeywordStepCount() int
        }
        class StepsWithoutActorVisitor {
            -List~String~ actors
            -List~String~ stepsWithoutActor
            +getStepsWithoutActor() List~String~
        }
        class NumberedTextVisitor {
            -StringBuilder text
            -Deque~Integer~ counters
            +leave(Step step) void
            +getNumberedText() String
        }
        class LevelLimitVisitor {
            -int maxLevel
            -Map~Step, Integer~ levels
            -Map~Step, List~Step~~ targets
            -Scenario result
            +LevelLimitVisitor(int maxLevel)
            +getResult() Scenario
        }
    }

    Scenario "1" *-- "0..*" Step : steps
    Step "1" *-- "0..*" Step : pod-kroki

    Scenario ..> ScenarioVisitor : accept()
    Step ..> ScenarioVisitor : accept()

    ScenarioVisitor <|.. StepCountVisitor
    ScenarioVisitor <|.. KeywordStepCountVisitor
    ScenarioVisitor <|.. StepsWithoutActorVisitor
    ScenarioVisitor <|.. NumberedTextVisitor
    ScenarioVisitor <|.. LevelLimitVisitor

    KeywordStepCountVisitor ..> Keyword : używa
    LevelLimitVisitor --> Scenario : result

    ScenarioController ..> Scenario : JSON do modelu
    ScenarioController ..> StepCountVisitor : tworzy
    ScenarioController ..> KeywordStepCountVisitor : tworzy
    ScenarioController ..> StepsWithoutActorVisitor : tworzy
    ScenarioController ..> NumberedTextVisitor : tworzy
    ScenarioController ..> LevelLimitVisitor : tworzy
    ScenarioRestExceptionHandler ..> ScenarioController : błędny JSON, HTTP 400
    ScenarioQualityCheckerApplication ..> ScenarioController : skanuje pakiet
```
