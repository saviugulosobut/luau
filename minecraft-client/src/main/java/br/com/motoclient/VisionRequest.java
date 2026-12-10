package br.com.motoclient;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Parses bounded requests; the catalog still has to confirm the target. */
record VisionRequest(Kind kind, String name, int count) {
    enum Kind { AUTO, ITEM, MOB, CLONE }
    static final int ITEM_LIMIT = 64, ENTITY_LIMIT = 8;
    private static final Pattern MOB_VERB = Pattern.compile("^(?:invoque|invocar|invoca|conjure|conjurar|conjura) +");
    private static final Pattern ITEM_VERB = Pattern.compile("^(?:entregue|entregar|entrega|me de|me da|me dar|me entregue|me entrega) +");
    private static final Pattern ARTICLE = Pattern.compile("^(?:um|uma|o|a|os|as|uns|umas) +");
    private static final Map<String, Integer> NUMBERS = Map.ofEntries(
            Map.entry("dois", 2), Map.entry("duas", 2), Map.entry("tres", 3), Map.entry("quatro", 4),
            Map.entry("cinco", 5), Map.entry("seis", 6), Map.entry("sete", 7), Map.entry("oito", 8),
            Map.entry("nove", 9), Map.entry("dez", 10), Map.entry("vinte", 20), Map.entry("trinta", 30),
            Map.entry("quarenta", 40), Map.entry("cinquenta", 50), Map.entry("sessenta", 60),
            Map.entry("setenta", 70), Map.entry("oitenta", 80), Map.entry("noventa", 90), Map.entry("cem", 100));
    private static final Pattern INTEGER = Pattern.compile("[+-]?[0-9]+");
    private static final String[] INTROS = {"eu gostaria de ", "gostaria de ", "eu queria ", "queria ", "eu imagino ", "eu quero ",
            "imagino ", "quero ", "voce pode ", "pode ", "preciso de "};

    static VisionRequest parse(String input) {
        String name = ImaginationText.clean(input);
        for (String prefix : INTROS) {
            if (name.startsWith(prefix)) { name = name.substring(prefix.length()); break; }
        }
        name = name.replaceFirst("^que (?:voce |eu )?(?=(?:crie|criar|gere|gerar|invoque|invocar|conjure|me de|me da|me entregue) )", "");
        Kind kind = Kind.AUTO;
        var mob = MOB_VERB.matcher(name);
        var item = ITEM_VERB.matcher(name);
        if (mob.find()) { kind = Kind.MOB; name = name.substring(mob.end()); }
        else if (item.find()) { kind = Kind.ITEM; name = name.substring(item.end()); }
        name = name.replaceFirst("^(?:crie|criar|cria|gere|gerar|gera|pedir) +", "");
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
            // Portuguese compound numbers, e.g. "vinte e duas", up to 99.
            if (NUMBERS.containsKey(first) && count >= 20 && count <= 90 && name.startsWith("e ")) {
                String[] words = name.split(" ", 3);
                Integer unit = words.length > 1 ? NUMBERS.get(words[1]) : null;
                if (words.length > 2 && ("um".equals(words[1]) || "uma".equals(words[1]))) {
                    count++; name = words[2];
                } else if (words.length > 2 && unit != null && unit >= 2 && unit <= 9) {
                    count += unit; name = words[2];
                }
            }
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
