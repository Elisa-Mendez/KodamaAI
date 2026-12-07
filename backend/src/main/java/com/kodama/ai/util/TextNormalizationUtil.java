package com.kodama.ai.util;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class TextNormalizationUtil {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9\\s]");

    private static final Set<String> SPANISH_STOPWORDS = Set.of(
            "a", "al", "algo", "ante", "asi", "como", "con", "contra", "cual", "cuando",
            "de", "del", "desde", "donde", "el", "ella", "ellas", "ellos", "en", "entre",
            "era", "es", "esa", "ese", "eso", "esta", "estan", "estas", "este", "esto",
            "fue", "ha", "hay", "hola", "la", "las", "le", "les", "lo", "los", "mas",
            "me", "mi", "mis", "muy", "ni", "no", "nos", "o", "para", "pero", "por",
            "porque", "que", "quien", "se", "ser", "si", "sin", "sobre", "son", "su",
            "sus", "te", "tiene", "tienen", "todo", "tu", "un", "una", "unas", "uno",
            "unos", "y", "ya", "yo", "buenas", "buenos", "dias", "tardes", "noches", "gracias"
    );

    private TextNormalizationUtil() {
    }

    public static String normalize(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }
        String decomposed = Normalizer.normalize(input.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        String withoutAccents = DIACRITICS.matcher(decomposed).replaceAll("");
        return NON_ALPHANUMERIC.matcher(withoutAccents).replaceAll(" ").replaceAll("\\s+", " ").trim();
    }

    public static Set<String> tokenizeMeaningful(String input) {
        String normalized = normalize(input);
        Set<String> tokens = new LinkedHashSet<>();
        if (normalized.isEmpty()) {
            return tokens;
        }
        Arrays.stream(normalized.split(" "))
                .filter(token -> token.length() >= 3)
                .filter(token -> !SPANISH_STOPWORDS.contains(token))
                .forEach(tokens::add);
        return tokens;
    }
}
