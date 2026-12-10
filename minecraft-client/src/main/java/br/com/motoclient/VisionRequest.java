package br.com.motoclient;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Parses bounded requests; the catalog still has to confirm the target. */
record VisionRequest(Kind kind, String name, int count) {
    enum Kind { AUTO, ITEM, MOB, CLONE }
    static final int ITEM_LIMIT = 64, ENTITY_LIMIT = 8;
    private static final Pattern MOB_VERB = Pattern.compile("^(?:invoque|invocar|conjure|conjurar) +");
    private static final Pattern ITEM_VERB = Pattern.compile("^(?:entregue|entregar|me de|me da|me entregue) +");
    private static final Pattern ARTICLE = Pattern.compile("^(?:um|uma|o|a|os|as) +");
    private static final Map<String, Integer> NUMBERS = Map.ofEntries(
            Map.entry("dois", 2), Map.entry("duas", 2), Map.entry("tres", 3), Map.entry("quatro", 4),
            Map.entry("cinco", 5), Map.entry("seis", 6), Map.entry("sete", 7), Map.entry("oito", 8),
            Map.entry("nove", 9), Map.entry("dez", 10), Map.entry("vinte", 20), Map.entry("trinta", 30),
            Map.entry("quarenta", 40), Map.entry("cinquenta", 50), Map.entry("sessenta", 60));
    private static final Pattern INTEGER = Pattern.compile("[+-]?[0-9]+");
    private static final String[] INTROS = {"eu gostaria de ", "gostaria de ", "eu imagino ", "eu quero ",
            "imagino ", "quero ", "pode ", "voce pode ", "preciso de "};

    static VisionRequest parse(String input) {
        String name = ImaginationText.clean(input);
        for (String prefix : INTROS) {
            if (name.startsWith(prefix)) { name = name.substring(prefix.length()); break; }
        }
        Kind kind = Kind.AUTO;
        var mob = MOB_VERB.matcher(name);
        var item = ITEM_VERB.matcher(name);
        if (mob.find()) { kind = Kind.MOB; name = name.substring(mob.end()); }
        else if (item.find()) { kind = Kind.ITEM; name = name.substring(item.end()); }
        name = name.replaceFirst("^(?:crie|criar|gere|gerar|pedir) +", "");
        name = ARTICLE.matcher(name).replaceFirst("");
        if (name.startsWith("mob ")) { kind = Kind.MOB; name = name.substring(4); }
        else if (name.startsWith("item ")) { kind = Kind.ITEM; name = name.substring(5); }

        int space = name.indexOf(' ');
        String first = space < 0 ? name : name.substring(0, space);
        int count = 1;
        if (NUMBERS.containsKey(first) || INTEGER.matcher(first).matches()) {
            try { count = NUMBERS.containsKey(first) ? NUMBERS.get(first) : Integer.parseInt(first); }
            catch (NumberFormatException invalid) { count = 0; }
            name = space < 0 ? "" : name.substring(space + 1);
        }
        if (kind != Kind.ITEM && (VisionAliases.cloneRequest(name)
                || name.matches("(?:clones(?: de mim)?|copias (?:de mim|minhas))"))) kind = Kind.CLONE;
        return new VisionRequest(kind, name, count);
    }

    static boolean validCount(int count, int limit) {
        return count >= 1 && count <= limit;
    }

    // Keep the exact spelling first. Only try singular variants if no exact name matches.
    static Set<String> variants(String name) {
        Set<String> names = new LinkedHashSet<>();
        names.add(name);
        int separator = name.indexOf(' ');
        String head = separator < 0 ? name : name.substring(0, separator);
        String rest = separator < 0 ? "" : name.substring(separator);
        if (!head.contains(":") && head.length() > 2 && head.endsWith("s")) {
            if (head.endsWith("oes")) names.add(head.substring(0, head.length() - 3) + "ao" + rest);
            if (head.endsWith("aes")) names.add(head.substring(0, head.length() - 3) + "ao" + rest);
            if (head.endsWith("is")) names.add(head.substring(0, head.length() - 2) + "l" + rest);
            if (head.endsWith("res")) names.add(head.substring(0, head.length() - 2) + rest);
            names.add(head.substring(0, head.length() - 1) + rest);
        }
        return names;
    }
}
