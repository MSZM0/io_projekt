package pl.put.poznan.sqc.model;

import java.util.Optional;

/**
 * Słowa kluczowe, od których może zaczynać się krok scenariusza
 * (zgodnie z notacją scenariuszy: {@code IF}, {@code ELSE}, {@code FOR EACH}).
 * <p>
 * Słowo kluczowe jest rozpoznawane, gdy tekst kroku (bez białych znaków na początku)
 * zaczyna się od niego, a bezpośrednio za nim jest koniec tekstu albo znak niebędący
 * literą ani cyfrą (np. dwukropek lub spacja). Dzięki temu {@code "IFFY"} nie jest
 * traktowane jako {@code IF}. Wielkość liter ma znaczenie: słowa kluczowe zapisuje się
 * wielkimi literami.
 */
public enum Keyword {

    /** Warunek: {@code IF}. */
    IF("IF"),

    /** Alternatywa warunku: {@code ELSE}. */
    ELSE("ELSE"),

    /** Pętla: {@code FOR EACH}. */
    FOR_EACH("FOR EACH");

    /** Tekst słowa kluczowego w notacji scenariusza. */
    private final String text;

    /**
     * Tworzy słowo kluczowe.
     *
     * @param text tekst słowa kluczowego w notacji scenariusza
     */
    Keyword(String text) {
        this.text = text;
    }

    /**
     * Zwraca tekst słowa kluczowego w notacji scenariusza.
     *
     * @return tekst słowa kluczowego, np. {@code "FOR EACH"}
     */
    public String getText() {
        return text;
    }

    /**
     * Rozpoznaje słowo kluczowe na początku tekstu kroku.
     *
     * @param stepText tekst kroku (może być {@code null})
     * @return rozpoznane słowo kluczowe albo pusty {@link Optional}, jeśli krok
     *         nie zaczyna się od słowa kluczowego
     */
    public static Optional<Keyword> detect(String stepText) {
        if (stepText == null) {
            return Optional.empty();
        }
        String trimmed = stepText.trim();
        for (Keyword keyword : values()) {
            if (keyword.isPrefixOf(trimmed)) {
                return Optional.of(keyword);
            }
        }
        return Optional.empty();
    }

    /**
     * Usuwa z początku tekstu kroku słowo kluczowe wraz z ewentualnym dwukropkiem
     * i białymi znakami.
     *
     * @param stepText tekst kroku (może być {@code null})
     * @return tekst kroku bez słowa kluczowego; tekst bez białych znaków na brzegach,
     *         jeśli słowa kluczowego nie było; pusty tekst dla {@code null}
     */
    public static String stripKeyword(String stepText) {
        if (stepText == null) {
            return "";
        }
        String trimmed = stepText.trim();
        Optional<Keyword> keyword = detect(trimmed);
        if (!keyword.isPresent()) {
            return trimmed;
        }
        String rest = trimmed.substring(keyword.get().text.length()).trim();
        if (rest.startsWith(":")) {
            rest = rest.substring(1).trim();
        }
        return rest;
    }

    /**
     * Sprawdza, czy tekst zaczyna się od tego słowa kluczowego jako osobnego słowa.
     *
     * @param trimmed tekst kroku bez białych znaków na początku
     * @return {@code true}, jeśli tekst zaczyna się od tego słowa kluczowego
     */
    private boolean isPrefixOf(String trimmed) {
        if (!trimmed.startsWith(text)) {
            return false;
        }
        int end = text.length();
        return end == trimmed.length() || !Character.isLetterOrDigit(trimmed.charAt(end));
    }
}
