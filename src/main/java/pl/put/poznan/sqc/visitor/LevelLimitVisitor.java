package pl.put.poznan.sqc.visitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Wizytator tworzący kopię scenariusza zawierającą pod-scenariusze tylko do określonego poziomu.
 * <p>
 * Realizuje element rejestru produktu nr 6 ("Scenariusz do określonego poziomu").
 * Kroki najwyższego poziomu mają poziom 1, ich bezpośrednie pod-kroki poziom 2 itd.
 * Do wyniku trafiają kroki o poziomie mniejszym lub równym limitowi, np.:
 * <ul>
 *   <li>poziom = 1 – tylko kroki scenariusza najwyższego poziomu (bez pod-kroków);</li>
 *   <li>poziom = 2 – kroki najwyższego poziomu oraz ich bezpośrednie pod-kroki.</li>
 * </ul>
 * Scenariusz wejściowy nie jest modyfikowany. Tytuł, aktorzy i aktor systemowy są kopiowane bez zmian.
 * <p>
 * Poziom kroku jest ustalany w trakcie przechodzenia struktury: odwiedzając krok, wizytator
 * zapamiętuje poziom jego pod-kroków (o jeden większy) oraz listę w kopii, do której mają trafić.
 * <p>
 * Przykład użycia:
 * <pre>
 * LevelLimitVisitor visitor = new LevelLimitVisitor(2);
 * scenario.accept(visitor);
 * Scenario limited = visitor.getResult();
 * </pre>
 */
public class LevelLimitVisitor implements ScenarioVisitor {

    /** Logger SLF4J tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(LevelLimitVisitor.class);

    /** Maksymalny poziom zagnieżdżenia kroków w wyniku (co najmniej 1). */
    private final int maxLevel;

    /** Poziomy kroków oryginalnego scenariusza, które zostały już zaplanowane do odwiedzenia. */
    private final Map<Step, Integer> levels = new IdentityHashMap<>();

    /** Listy kroków w kopii, do których należy dodać kopie odpowiednich kroków oryginału. */
    private final Map<Step, List<Step>> targets = new IdentityHashMap<>();

    /** Kopia scenariusza ograniczona do {@link #maxLevel} (tworzona w {@link #visit(Scenario)}). */
    private Scenario result;

    /**
     * Tworzy wizytator ograniczający scenariusz do podanego poziomu.
     *
     * @param maxLevel maksymalny poziom zagnieżdżenia (1 = tylko scenariusz najwyższego poziomu)
     * @throws IllegalArgumentException gdy {@code maxLevel} jest mniejszy od 1
     */
    public LevelLimitVisitor(int maxLevel) {
        if (maxLevel < 1) {
            throw new IllegalArgumentException("Poziom musi być liczbą większą lub równą 1, podano: " + maxLevel);
        }
        this.maxLevel = maxLevel;
    }

    /**
     * Odwiedza scenariusz: tworzy jego kopię (bez kroków) i oznacza kroki najwyższego
     * poziomu jako kroki poziomu 1, które mają trafić do listy kroków kopii.
     *
     * @param scenario odwiedzany scenariusz
     */
    @Override
    public void visit(Scenario scenario) {
        logger.debug("Ograniczanie scenariusza '{}' do poziomu {}", scenario.getTitle(), maxLevel);

        result = new Scenario();
        result.setTitle(scenario.getTitle());
        result.setActors(new ArrayList<>(scenario.getActors()));
        result.setSystemActor(scenario.getSystemActor());

        schedule(scenario.getSteps(), 1, result.getSteps());
    }

    /**
     * Odwiedza krok: jeśli jego poziom nie przekracza limitu, dodaje jego kopię do wyniku
     * i planuje odwiedzenie pod-kroków na kolejnym poziomie. Kroki powyżej limitu są pomijane.
     *
     * @param step odwiedzany krok
     */
    @Override
    public void visit(Step step) {
        Integer level = levels.get(step);
        if (level == null) {
            logger.debug("Pominięto krok powyżej poziomu {}: '{}'", maxLevel, step.getText());
            return;
        }

        Step copy = new Step(step.getText());
        targets.get(step).add(copy);
        logger.debug("Krok poziomu {}: '{}'", level, step.getText());

        schedule(step.getSteps(), level + 1, copy.getSteps());
    }

    /**
     * Zwraca scenariusz ograniczony do zadanego poziomu.
     *
     * @return kopia scenariusza lub {@code null}, jeśli wizytator nie odwiedził jeszcze żadnego scenariusza
     */
    public Scenario getResult() {
        return result;
    }

    /**
     * Zapamiętuje poziom i docelową listę w kopii dla podanych kroków, o ile mieszczą się w limicie.
     *
     * @param steps  kroki oryginalnego scenariusza
     * @param level  poziom tych kroków
     * @param target lista w kopii, do której mają trafić kopie tych kroków
     */
    private void schedule(List<Step> steps, int level, List<Step> target) {
        if (level > maxLevel) {
            return;
        }
        for (Step child : steps) {
            levels.put(child, level);
            targets.put(child, target);
        }
    }
}
