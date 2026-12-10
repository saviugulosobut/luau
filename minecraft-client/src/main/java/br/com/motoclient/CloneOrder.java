package br.com.motoclient;

/** Order IDs are stable on the wire and in saved clone data. */
enum CloneOrder {
    COLLECT(0, "coletar", true), MINE(1, "minerar", true), HUNT(2, "cacar", true),
    GUARD(3, "proteger", false), FOLLOW(4, "seguir", false), RETURN(5, "voltar", false),
    DISMISS(6, "dispensar", false), WAIT(7, "esperar", false), SWEEP(8, "varrer", true);

    final int id;
    final String verb;
    final boolean acceptsTarget;

    CloneOrder(int id, String verb, boolean acceptsTarget) {
        this.id = id;
        this.verb = verb;
        this.acceptsTarget = acceptsTarget;
    }

    static CloneOrder fromId(int id) {
        for (CloneOrder order : values()) if (order.id == id) return order;
        return null;
    }

    static Request parse(String input) {
        String text = ImaginationText.normalize(input);
        int split = text.indexOf(' ');
        String verb = split < 0 ? text : text.substring(0, split);
        String target = split < 0 ? "" : text.substring(split + 1).strip();
        for (CloneOrder order : values()) {
            if (order.verb.equals(verb) && (target.isEmpty() || order.acceptsTarget)) {
                return new Request(order, target);
            }
        }
        return null;
    }

    record Request(CloneOrder order, String target) { }
}
