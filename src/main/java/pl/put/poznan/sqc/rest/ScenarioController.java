package pl.put.poznan.sqc.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.visitor.KeywordStepCountVisitor;
import pl.put.poznan.sqc.visitor.NumberedTextVisitor;
import pl.put.poznan.sqc.visitor.StepCountVisitor;
import pl.put.poznan.sqc.visitor.StepsWithoutActorVisitor;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Kontroler REST udostępniający funkcje analizy scenariuszy.
 * Każdy endpoint przyjmuje scenariusz w formacie JSON (metoda POST),
 * uruchamia odpowiedniego wizytatora i zwraca wynik w formacie JSON.
 */
@RestController
@RequestMapping("/api/scenario")
public class ScenarioController {

    /** Logger SLF4J tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(ScenarioController.class);

    /**
     * Zwraca liczbę wszystkich kroków scenariusza, łącznie z pod-scenariuszami.
     * <p>
     * Przykładowa odpowiedź: {@code {"stepCount": 12}}
     *
     * @param scenario scenariusz przesłany w treści żądania
     * @return obiekt JSON z polem {@code stepCount}
     */
    @PostMapping(value = "/step-count", produces = "application/json")
    public Map<String, Integer> stepCount(@RequestBody Scenario scenario) {
        logger.info("Żądanie step-count dla scenariusza '{}'", scenario.getTitle());

        StepCountVisitor visitor = new StepCountVisitor();
        scenario.accept(visitor);
        int count = visitor.getStepCount();

        logger.info("Wynik step-count: {}", count);
        return Collections.singletonMap("stepCount", count);
    }

    /**
     * Zwraca liczbę kroków (na dowolnym poziomie zagnieżdżenia) rozpoczynających się
     * od słowa kluczowego IF, ELSE lub FOR EACH.
     * <p>
     * Przykładowa odpowiedź: {@code {"keywordStepCount": 2}}
     *
     * @param scenario scenariusz przesłany w treści żądania
     * @return obiekt JSON z polem {@code keywordStepCount}
     */
    @PostMapping(value = "/keyword-step-count", produces = "application/json")
    public Map<String, Integer> keywordStepCount(@RequestBody Scenario scenario) {
        logger.info("Żądanie keyword-step-count dla scenariusza '{}'", scenario.getTitle());

        KeywordStepCountVisitor visitor = new KeywordStepCountVisitor();
        scenario.accept(visitor);
        int count = visitor.getKeywordStepCount();

        logger.info("Wynik keyword-step-count: {}", count);
        return Collections.singletonMap("keywordStepCount", count);
    }

    /**
     * Zwraca scenariusz w postaci tekstu z numeracją kroków ({@code 1.}, {@code 4.3.}, ...),
     * gotowego do włączenia do dokumentacji.
     * <p>
     * Przykładowa odpowiedź: {@code {"numberedText": "Tytuł: Dodanie książki\n...\n1. Bibliotekarz ...\n"}}
     *
     * @param scenario scenariusz przesłany w treści żądania
     * @return obiekt JSON z polem {@code numberedText}
     */
    @PostMapping(value = "/numbered-text", produces = "application/json")
    public Map<String, String> numberedText(@RequestBody Scenario scenario) {
        logger.info("Żądanie numbered-text dla scenariusza '{}'", scenario.getTitle());

        NumberedTextVisitor visitor = new NumberedTextVisitor();
        scenario.accept(visitor);
        String text = visitor.getNumberedText();

        logger.info("Wynik numbered-text: {} znaków", text.length());
        return Collections.singletonMap("numberedText", text);
    }

    /**
     * Zwraca listę kroków (na dowolnym poziomie zagnieżdżenia), które nie rozpoczynają się
     * od aktora. Słowa kluczowe są pomijane.
     * <p>
     * Przykładowa odpowiedź: {@code {"stepsWithoutActor": ["Wyświetla się formularz."]}}
     *
     * @param scenario scenariusz przesłany w treści żądania
     * @return obiekt JSON z polem {@code stepsWithoutActor} (pusta lista, gdy brak błędów)
     */
    @PostMapping(value = "/steps-without-actor", produces = "application/json")
    public Map<String, List<String>> stepsWithoutActor(@RequestBody Scenario scenario) {
        logger.info("Żądanie steps-without-actor dla scenariusza '{}'", scenario.getTitle());

        StepsWithoutActorVisitor visitor = new StepsWithoutActorVisitor();
        scenario.accept(visitor);
        List<String> result = visitor.getStepsWithoutActor();

        logger.info("Wynik steps-without-actor: {} kroków bez aktora", result.size());
        return Collections.singletonMap("stepsWithoutActor", result);
    }
}
