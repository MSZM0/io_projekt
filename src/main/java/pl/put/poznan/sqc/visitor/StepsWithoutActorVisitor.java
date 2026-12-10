package pl.put.poznan.sqc.visitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.sqc.model.Scenario;
import pl.put.poznan.sqc.model.Step;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Wizytator wyszukujący kroki, które nie rozpoczynają się od nazwy aktora.
 * <p>
 * Realizuje element rejestru produktu nr 4 ("Kroki nie zaczynające się od aktora").
 * Aktorami są wszystkie osoby z listy {@code actors} scenariusza oraz aktor systemowy
 * ({@code systemActor}). Sprawdzane są kroki na dowolnym poziomie zagnieżdżenia.
 * <p>
 * Zasady:
 * <ul>
 *   <li>słowa kluczowe {@code IF}, {@code ELSE} (z dwukropkiem lub bez) na początku kroku
 *       są pomijane, a od aktora musi zaczynać się dalsza część tekstu,
 *       np. {@code "IF: Bibliotekarz pragnie..."} jest poprawny;</li>
 *   <li>krok składający się wyłącznie ze słowa kluczowego (np. {@code "ELSE:"}) jest pomijany;</li>
 *   <li>krok {@code FOR EACH ...} jest pomijany, ponieważ jest nagłówkiem pętli
 *       (wskazuje element, po którym iterujemy, a nie aktora wykonującego czynność);</li>
 *   <li>porównanie nazwy aktora nie uwzględnia wielkości liter, a po nazwie aktora musi być
 *       koniec tekstu albo znak niebędący literą/cyfrą (tak aby "Systemowy" nie pasował do "System").</li>
 * </ul>
 * Wynikiem jest lista tekstów niepoprawnych kroków w kolejności ich wystąpienia;
 * jeśli wszystkie kroki są poprawne, lista jest pusta.
 */
public class StepsWithoutActorVisitor implements ScenarioVisitor {

    /** Logger SLF4J tej klasy. */
    private static final Logger logger = LoggerFactory.getLogger(StepsWithoutActorVisitor.class);

    /** Słowa kluczowe, które są pomijane przed sprawdzeniem aktora. */
    private static final String[] SKIPPED_KEYWORDS = {"IF", "ELSE"};

    /** Słowo kluczowe nagłówka pętli; kroki zaczynające się od niego nie są sprawdzane. */
    private static final String LOOP_KEYWORD = "FOR EACH";

    /** Nazwy aktorów (zwykłych i systemowego) odczytane z odwiedzonego scenariusza. */
    private final List<String> actors = new ArrayList<>();

    /** Teksty kroków, które nie rozpoczynają się od aktora. */
    private final List<String> stepsWithoutActor = new ArrayList<>();

    /**
     * Odwiedza scenariusz i zapamiętuje jego aktorów (wraz z aktorem systemowym),
     * aby móc później sprawdzać kolejne kroki.
     *
     * @param scenario odwiedzany scenariusz
     */
    @Override
    public void visit(Scenario scenario) {
        if (scenario.getActors() != null) {
            for (String actor : scenario.getActors()) {
                addActor(actor);
            }
        }
        addActor(scenario.getSystemActor());
        logger.debug("Aktorzy scenariusza '{}': {}", scenario.getTitle(), actors);
    }

    /**
     * Odwiedza krok i, jeśli nie rozpoczyna się on od aktora
     * (po pominięciu słów kluczowych), dodaje jego tekst do wyniku.
     *
     * @param step odwiedzany krok
     */
    @Override
    public void visit(Step step) {
        String text = step.getText() == null ? "" : step.getText().trim();

        if (startsWithKeyword(text, LOOP_KEYWORD)) {
            logger.debug("Pominięto nagłówek pętli: '{}'", text);
            return;
        }

        String rest = removeKeyword(text);
        if (rest.isEmpty()) {
            logger.debug("Pominięto krok zawierający tylko słowo kluczowe: '{}'", text);
            return;
        }

        if (!startsWithActor(rest)) {
            logger.debug("Krok bez aktora: '{}'", text);
            stepsWithoutActor.add(step.getText());
        }
    }

    /**
     * Zwraca listę kroków, które nie rozpoczynają się od aktora.
     *
     * @return niemodyfikowalna lista tekstów kroków (pusta, gdy wszystkie kroki są poprawne)
     */
    public List<String> getStepsWithoutActor() {
        return Collections.unmodifiableList(stepsWithoutActor);
    }

    /**
     * Dodaje aktora do listy znanych aktorów, pomijając wartości puste.
     *
     * @param actor nazwa aktora (może być {@code null})
     */
    private void addActor(String actor) {
        if (actor != null && !actor.trim().isEmpty()) {
            actors.add(actor.trim());
        }
    }

    /**
     * Usuwa z początku tekstu słowo kluczowe {@code IF} lub {@code ELSE}
     * wraz z ewentualnym dwukropkiem i białymi znakami.
     *
     * @param text tekst kroku (bez białych znaków na początku)
     * @return tekst bez słowa kluczowego lub tekst niezmieniony, jeśli słowa kluczowego nie było
     */
    private String removeKeyword(String text) {
        for (String keyword : SKIPPED_KEYWORDS) {
            if (startsWithKeyword(text, keyword)) {
                String rest = text.substring(keyword.length()).trim();
                if (rest.startsWith(":")) {
                    rest = rest.substring(1).trim();
                }
                return rest;
            }
        }
        return text;
    }

    /**
     * Sprawdza, czy tekst zaczyna się od podanego słowa kluczowego jako osobnego słowa
     * (wielkość liter ma znaczenie, zgodnie z notacją scenariuszy).
     *
     * @param text    sprawdzany tekst
     * @param keyword słowo kluczowe
     * @return {@code true}, jeśli tekst zaczyna się od słowa kluczowego
     */
    private boolean startsWithKeyword(String text, String keyword) {
        return text.startsWith(keyword) && isWordEnd(text, keyword.length());
    }

    /**
     * Sprawdza, czy tekst zaczyna się od nazwy któregokolwiek z aktorów
     * (bez rozróżniania wielkości liter, jako całe słowo/słowa).
     *
     * @param text sprawdzany tekst (po usunięciu słowa kluczowego)
     * @return {@code true}, jeśli tekst zaczyna się od aktora
     */
    private boolean startsWithActor(String text) {
        for (String actor : actors) {
            if (text.regionMatches(true, 0, actor, 0, actor.length())
                    && isWordEnd(text, actor.length())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Sprawdza, czy na danej pozycji kończy się słowo, tzn. jest tam koniec tekstu
     * albo znak niebędący literą ani cyfrą.
     *
     * @param text  tekst
     * @param index pozycja bezpośrednio za sprawdzanym słowem
     * @return {@code true}, jeśli słowo kończy się na tej pozycji
     */
    private boolean isWordEnd(String text, int index) {
        return index >= text.length() || !Character.isLetterOrDigit(text.charAt(index));
    }
}
