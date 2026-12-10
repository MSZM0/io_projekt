package pl.put.poznan.sqc.model;

import pl.put.poznan.sqc.visitor.ScenarioVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * Scenariusz wymagań funkcjonalnych: tytuł, aktorzy, aktor systemowy i lista kroków.
 * Odpowiada strukturze JSON przyjmowanej przez REST API.
 */
public class Scenario {

    /** Tytuł scenariusza. */
    private String title;

    /** Aktorzy zewnętrzni (np. "Bibliotekarz"). */
    private List<String> actors = new ArrayList<>();

    /** Aktor systemowy (np. "System"). */
    private String systemActor;

    /** Kroki najwyższego poziomu. */
    private List<Step> steps = new ArrayList<>();

    /** Konstruktor bezargumentowy wymagany przez Jacksona. */
    public Scenario() {
    }

    /**
     * Przyjmuje wizytatora: odwiedza najpierw scenariusz, a potem kolejno wszystkie kroki
     * (wraz z ich pod-krokami).
     *
     * @param visitor wizytator
     */
    public void accept(ScenarioVisitor visitor) {
        visitor.visit(this);
        for (Step step : steps) {
            step.accept(visitor);
        }
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getActors() {
        return actors;
    }

    public void setActors(List<String> actors) {
        this.actors = actors == null ? new ArrayList<>() : actors;
    }

    public String getSystemActor() {
        return systemActor;
    }

    public void setSystemActor(String systemActor) {
        this.systemActor = systemActor;
    }

    public List<Step> getSteps() {
        return steps;
    }

    public void setSteps(List<Step> steps) {
        this.steps = steps == null ? new ArrayList<>() : steps;
    }
}
