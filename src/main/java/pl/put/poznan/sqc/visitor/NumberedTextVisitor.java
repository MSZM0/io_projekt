package pl.put.poznan.sqc.visitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/**
 * Wizytator tworzący tekstową postać scenariusza z numeracją kroków.
 * <p>
 * Realizuje element rejestru produktu nr 5 ("Scenariusz jako tekst z numeracją").
 * Zasady numeracji:
 * <ul>
 *   <li>kolejne kroki na danym poziomie mają numery zwiększane o jeden, zaczynając od 1,
 *       zakończone kropką ({@code 1.}, {@code 2.}, ...);</li>
 *   <li>numer kroku zagnieżdżonego powstaje z numeru rodzica i numeru na danym poziomie
 *       (np. {@code 4.3.}).</li>
 * </ul>
 * Tekst zaczyna się nagłówkiem (tytuł, aktorzy, aktor systemowy), po którym następuje pusta
 * linia i ponumerowane kroki. Każdy poziom zagnieżdżenia jest dodatkowo wcięty o dwie spacje.
 * <p>
 * Wizytator śledzi poziom zagnieżdżenia za pomocą stosu liczników: {@link #visit(Step)}
 * zwiększa licznik bieżącego poziomu i otwiera nowy poziom, a {@link #leave(Step)} go zamyka.
 * <p>
 * Przykład użycia:
 * <pre>
 * NumberedTextVisitor visitor = new NumberedTextVisitor();
 * scenario.accept(visitor);
 * String text = visitor.getNumberedText();
 * </pre>
 */
public class NumberedTextVisitor implements ScenarioVisitor {

    /** Logger SLF4J tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(NumberedTextVisitor.class);

    /** Separator linii w tworzonym tekście. */
    private static final String NEW_LINE = "\n";

    /** Wcięcie dodawane dla każdego poziomu zagnieżdżenia. */
    private static final String INDENT = "  ";

    /** Tworzony tekst scenariusza. */
    private final StringBuilder text = new StringBuilder();

    /**
     * Stos liczników kroków: element na dnie odpowiada najwyższemu poziomowi,
     * a element na szczycie poziomowi, na którym aktualnie numerowane są kroki.
     */
    private final Deque<Integer> counters = new ArrayDeque<>();

    /** Tworzy wizytatora gotowego do numerowania kroków od najwyższego poziomu. */
    public NumberedTextVisitor() {
        counters.push(0);
    }

    /**
     * Odwiedza scenariusz i dopisuje nagłówek: tytuł, aktorów i aktora systemowego
     * (pomijając pola puste), a po nim pustą linię.
     *
     * @param scenario odwiedzany scenariusz
     */
    @Override
    public void visit(Scenario scenario) {
        logger.debug("Rozpoczęto numerowanie kroków scenariusza '{}'", scenario.getTitle());
        if (scenario.getTitle() != null) {
            text.append("Tytuł: ").append(scenario.getTitle()).append(NEW_LINE);
        }
        if (scenario.getActors() != null && !scenario.getActors().isEmpty()) {
            text.append("Aktorzy: ").append(String.join(", ", scenario.getActors())).append(NEW_LINE);
        }
        if (scenario.getSystemActor() != null) {
            text.append("Aktor systemowy: ").append(scenario.getSystemActor()).append(NEW_LINE);
        }
        if (text.length() > 0) {
            text.append(NEW_LINE);
        }
    }

    /**
     * Odwiedza krok: nadaje mu kolejny numer na bieżącym poziomie, dopisuje linię
     * z wcięciem, numerem i treścią kroku, a następnie otwiera nowy poziom numeracji
     * dla jego pod-kroków.
     *
     * @param step odwiedzany krok
     */
    @Override
    public void visit(Step step) {
        counters.push(counters.pop() + 1);
        String number = currentNumber();
        int depth = counters.size() - 1;

        for (int i = 0; i < depth; i++) {
            text.append(INDENT);
        }
        String stepText = step.getText() == null ? "" : step.getText();
        text.append(number).append(' ').append(stepText).append(NEW_LINE);
        logger.debug("Krok {} '{}'", number, stepText);

        counters.push(0);
    }

    /**
     * Zamyka poziom numeracji pod-kroków danego kroku, wracając do poziomu jego rodzica.
     *
     * @param step krok, którego odwiedzanie się zakończyło
     */
    @Override
    public void leave(Step step) {
        counters.pop();
    }

    /**
     * Zwraca tekstową postać scenariusza z numeracją kroków.
     *
     * @return tekst scenariusza (nagłówek i ponumerowane kroki, każdy w osobnej linii)
     */
    public String getNumberedText() {
        return text.toString();
    }

    /**
     * Składa numer bieżącego kroku z liczników wszystkich poziomów, od najwyższego,
     * np. {@code 4.3.1.}.
     *
     * @return numer kroku zakończony kropką
     */
    private String currentNumber() {
        StringBuilder number = new StringBuilder();
        Iterator<Integer> fromTop = counters.descendingIterator();
        while (fromTop.hasNext()) {
            number.append(fromTop.next()).append('.');
        }
        return number.toString();
    }
}
