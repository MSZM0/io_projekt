package pl.put.poznan.sqc.model;

import pl.put.poznan.sqc.visitor.ScenarioVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * Pojedynczy krok scenariusza. Krok może zawierać pod-kroki (pod-scenariusz),
 * np. krok zaczynający się od słowa kluczowego {@code IF} lub {@code FOR EACH}.
 */
public class Step {

    /** Treść kroku, np. "Bibliotekarz podaje dane książki." */
    private String text;

    /** Pod-kroki tego kroku (pusta lista, gdy brak pod-scenariusza). */
    private List<Step> steps = new ArrayList<>();

    /** Konstruktor bezargumentowy wymagany przez Jacksona. */
    public Step() {
    }

    /**
     * Tworzy krok bez pod-kroków.
     *
     * @param text treść kroku
     */
    public Step(String text) {
        this.text = text;
    }

    /**
     * Tworzy krok z pod-krokami.
     *
     * @param text  treść kroku
     * @param steps pod-kroki
     */
    public Step(String text, List<Step> steps) {
        this.text = text;
        setSteps(steps);
    }

    /**
     * Przyjmuje wizytatora: odwiedza najpierw ten krok, potem rekurencyjnie jego pod-kroki,
     * a na końcu informuje wizytatora o zakończeniu odwiedzania tego kroku
     * ({@link ScenarioVisitor#leave(Step)}).
     *
     * @param visitor wizytator
     */
    public void accept(ScenarioVisitor visitor) {
        visitor.visit(this);
        for (Step step : steps) {
            step.accept(visitor);
        }
        visitor.leave(this);
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<Step> getSteps() {
        return steps;
    }

    public void setSteps(List<Step> steps) {
        this.steps = steps == null ? new ArrayList<>() : steps;
    }
}
