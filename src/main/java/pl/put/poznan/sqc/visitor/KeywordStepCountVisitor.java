package pl.put.poznan.sqc.visitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Keyword;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.Optional;

/**
 * Wizytator zliczający kroki scenariusza rozpoczynające się od słowa kluczowego
 * ({@code IF}, {@code ELSE}, {@code FOR EACH}) na wszystkich poziomach zagnieżdżenia.
 * <p>
 * Realizuje element rejestru produktu nr 3 ("Liczba kroków ze słowami kluczowymi").
 * Każdy krok zaczynający się od słowa kluczowego zwiększa wynik o jeden; scenariusz
 * bez takich kroków daje wynik 0. Sposób rozpoznawania słów kluczowych opisuje {@link Keyword}.
 * <p>
 * Przykład użycia:
 * <pre>
 * KeywordStepCountVisitor visitor = new KeywordStepCountVisitor();
 * scenario.accept(visitor);
 * int count = visitor.getKeywordStepCount();
 * </pre>
 */
public class KeywordStepCountVisitor implements ScenarioVisitor {

    /** Logger SLF4J tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(KeywordStepCountVisitor.class);

    /** Liczba znalezionych do tej pory kroków ze słowem kluczowym. */
    private int keywordStepCount = 0;

    /** Tworzy wizytatora z licznikiem ustawionym na zero. */
    public KeywordStepCountVisitor() {
    }

    /**
     * Odwiedza scenariusz. Sam scenariusz nie jest krokiem, więc nie zmienia licznika;
     * jego kroki zostaną odwiedzone osobno przez {@link Scenario#accept(ScenarioVisitor)}.
     *
     * @param scenario odwiedzany scenariusz
     */
    @Override
    public void visit(Scenario scenario) {
        logger.debug("Rozpoczęto zliczanie kroków ze słowami kluczowymi w scenariuszu '{}'",
                scenario.getTitle());
    }

    /**
     * Odwiedza krok i zwiększa licznik, jeśli krok zaczyna się od słowa kluczowego.
     * Pod-kroki zostaną odwiedzone osobno przez {@link Step#accept(ScenarioVisitor)}.
     *
     * @param step odwiedzany krok
     */
    @Override
    public void visit(Step step) {
        Optional<Keyword> keyword = Keyword.detect(step.getText());
        if (keyword.isPresent()) {
            keywordStepCount++;
            logger.debug("Krok ze słowem kluczowym {}: '{}'", keyword.get(), step.getText());
        }
    }

    /**
     * Zwraca liczbę kroków rozpoczynających się od słowa kluczowego.
     *
     * @return liczba kroków ze słowem kluczowym (0, gdy nie ma takich kroków)
     */
    public int getKeywordStepCount() {
        return keywordStepCount;
    }
}
