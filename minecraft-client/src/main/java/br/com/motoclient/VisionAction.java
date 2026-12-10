package br.com.motoclient;

/** Stable identifiers sent over the network. */
enum VisionAction {
    DAY(0, "dia"), NIGHT(1, "noite"), RAIN(2, "chuva"), CLEAR(3, "sol"), HEAL(4, "curar"), CLONE(5, "outro de mim"),
    FEED(6, "saciar"), CLEANSE(7, "purificar"), REPAIR(8, "consertar");
    final int id;
    final String word;
    VisionAction(int id, String word) { this.id = id; this.word = word; }
    static VisionAction fromId(int id) {
        for (VisionAction action : values()) if (action.id == id) return action;
        return null;
    }
    static VisionAction fromText(String text) {
        String cleaned = ImaginationText.normalize(text);
        if (VisionAliases.cloneRequest(cleaned)) return CLONE;
        if (cleaned.equals("tirar fome") || cleaned.equals("encher fome")) return FEED;
        if (cleaned.equals("remover efeitos negativos")) return CLEANSE;
        if (cleaned.equals("consertar item") || cleaned.equals("reparar item")) return REPAIR;
        for (VisionAction action : values()) if (action.word.equals(cleaned)) return action;
        return null;
    }
}
