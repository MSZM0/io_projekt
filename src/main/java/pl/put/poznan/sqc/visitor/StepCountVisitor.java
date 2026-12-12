package pl.put.poznan.sqc.visitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

/**
 * Wizytator zliczający wszystkie kroki scenariusza, łącznie z krokami
 * we wszystkich bezpośrednich i pośrednich pod-scenariuszach.
 * <p>
 * Realizuje element rejestru produktu nr 2 ("Liczba kroków").
 * Dla scenariusza pustego (bez kroków) wynikiem jest 0.
 * <p>
 * Przykład użycia:
 * <pre>
 * StepCountVisitor visitor = new StepCountVisitor();
 * scenario.accept(visitor);
 * int count = visitor.getStepCount();
 * </pre>
 */
public class StepCountVisitor implements ScenarioVisitor {

    /** Logger SLF4J tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(StepCountVisitor.class);

    /** Liczba kroków odwiedzonych do tej pory. */
    private int stepCount = 0;

    /**
     * Odwiedza scenariusz. Sam scenariusz nie jest krokiem, więc nie zwiększa licznika;
     * jego kroki zostaną odwiedzone osobno przez {@link Scenario#accept(ScenarioVisitor)}.
     *
     * @param scenario odwiedzany scenariusz
     */
    @Override
    public void visit(Scenario scenario) {
        logger.debug("Rozpoczęto zliczanie kroków scenariusza '{}'", scenario.getTitle());
    }

    /**
     * Odwiedza pojedynczy krok i zwiększa licznik o jeden.
     * Pod-kroki zostaną odwiedzone osobno przez {@link Step#accept(ScenarioVisitor)}.
     *
     * @param step odwiedzany krok
     */
    @Override
    public void visit(Step step) {
        stepCount++;
        logger.debug("Krok nr {}: '{}'", stepCount, step.getText());
    }

    /**
     * Zwraca liczbę wszystkich odwiedzonych kroków.
     *
     * @return liczba kroków (0 dla scenariusza pustego)
     */
    public int getStepCount() {
        return stepCount;
    }
}
