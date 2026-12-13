package pl.put.poznan.sqc.visitor;

import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

/**
 * Interfejs wizytatora (wzorzec projektowy Wizytator) do analizy scenariusza
 * i jego pod-scenariuszy. Każda funkcja analizy to osobna implementacja tego interfejsu.
 * <p>
 * Przechodzenie struktury realizują metody {@code accept} w klasach modelu:
 * najpierw odwiedzany jest scenariusz, potem kolejno jego kroki,
 * a każdy krok przed swoimi pod-krokami. Po pod-krokach wywoływana jest metoda
 * {@link #leave(Step)}.
 */
public interface ScenarioVisitor {

    /**
     * Odwiedza scenariusz (wywoływane raz, przed odwiedzeniem kroków).
     *
     * @param scenario odwiedzany scenariusz
     */
    void visit(Scenario scenario);

    /**
     * Odwiedza krok (wywoływane dla każdego kroku na każdym poziomie zagnieżdżenia).
     *
     * @param step odwiedzany krok
     */
    void visit(Step step);

    /**
     * Wywoływane po odwiedzeniu kroku i wszystkich jego pod-kroków, czyli przy wyjściu
     * z danego poziomu zagnieżdżenia. Pozwala wizytatorom śledzić głębokość struktury
     * (np. przy numeracji kroków). Domyślna implementacja nic nie robi, więc wizytatory,
     * które tego nie potrzebują, nie muszą jej nadpisywać.
     *
     * @param step krok, którego odwiedzanie właśnie się zakończyło
     */
    default void leave(Step step) {
    }
}
