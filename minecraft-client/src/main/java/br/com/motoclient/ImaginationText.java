package br.com.motoclient;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Normalizes a small set of Portuguese request prefixes; it is not an AI parser. */
final class ImaginationText {
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final String[] PREFIXES = {"eu imagino ", "eu quero ", "imagino ", "quero ", "criar ", "crie ", "pedir ", "me de ", "me da ", "invocar ", "invoque "};
    private static final String[] ARTICLES = {"um ", "uma ", "o ", "a "};
    private ImaginationText() { }
    static String clean(String text) {
        return MARKS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD))
                .replaceAll("").toLowerCase(Locale.ROOT).strip().replaceAll("\\s+", " ")
                .replaceFirst("[.!?]+$", "").replaceFirst("(?:,? por favor)$", "").strip();
    }
    static String normalize(String text) {
        String normalized = clean(text);
        for (String prefix : PREFIXES) {
            if (normalized.startsWith(prefix)) {
                normalized = normalized.substring(prefix.length()).trim();
                for (String article : ARTICLES) {
                    if (normalized.startsWith(article)) { normalized = normalized.substring(article.length()).trim(); break; }
                }
                break;
            }
        }
        if (normalized.equals("me curar")) return "curar";
        return normalized;
    }
}
