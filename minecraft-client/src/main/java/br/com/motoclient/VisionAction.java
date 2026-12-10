package br.com.motoclient;

/** Stable identifiers sent over the network. */
enum VisionAction {
    DAY(0, "dia"), NIGHT(1, "noite"), RAIN(2, "chuva"), CLEAR(3, "sol"), HEAL(4, "curar"), CLONE(5, "outro de mim"),
    FEED(6, "saciar"), CLEANSE(7, "purificar"), REPAIR(8, "consertar"),
    NIGHT_VISION(9, "enxergar no escuro"), WATER_BREATH(10, "respirar debaixo d'agua"),
    FIRE_GUARD(11, "resistir ao fogo"), SOFT_LANDING(12, "cair devagar"),
    THUNDER(13, "trovoada"), DAWN(14, "amanhecer"), SUNSET(15, "anoitecer"),
    AIR(16, "recuperar ar"), EXTINGUISH(17, "apagar meu fogo"),
    SPEED(18, "velocidade"), STRENGTH(19, "forca"), REGENERATION(20, "regeneracao"),
    RESISTANCE(21, "resistencia"), HASTE(22, "pressa"), JUMP(23, "super salto"),
    INVISIBLE(24, "invisibilidade");
    final int id;
    final String word;
    VisionAction(int id, String word) { this.id = id; this.word = word; }
    static VisionAction fromId(int id) {
        for (VisionAction action : values()) if (action.id == id) return action;
        return null;
    }
    static VisionAction fromText(String text) {
        String cleaned = ImaginationText.normalize(text);
        cleaned = switch (cleaned) {
            case "visao noturna", "ver no escuro", "enxergar a noite" -> NIGHT_VISION.word;
            case "respiracao aquatica", "respirar na agua", "respirar debaixo da agua" -> WATER_BREATH.word;
            case "resistencia ao fogo", "protecao contra fogo" -> FIRE_GUARD.word;
            case "queda lenta", "flutuar na queda" -> SOFT_LANDING.word;
            case "tempestade", "chamar tempestade" -> THUNDER.word;
            case "nascer do sol", "faca amanhecer" -> DAWN.word;
            case "por do sol", "faca anoitecer" -> SUNSET.word;
            case "recuperar folego", "encher oxigenio" -> AIR.word;
            case "apagar fogo", "me apagar" -> EXTINGUISH.word;
            case "pare de chover", "parar chuva", "limpar o ceu" -> CLEAR.word;
            case "que seja dia", "que seja de dia", "que fique de dia", "que fique dia", "agora e dia", "e dia" -> DAY.word;
            case "que seja noite", "que seja de noite", "que fique de noite", "que fique noite", "agora e noite", "e noite" -> NIGHT.word;
            case "que chova", "faca chover", "chovendo" -> RAIN.word;
            case "que pare de chover", "que fique ensolarado", "que tenha sol" -> CLEAR.word;
            case "cura", "me cure", "curar minha vida", "recuperar vida", "recuperar minha vida", "restaurar vida", "restaurar minha vida" -> HEAL.word;
            case "estou com fome", "estou faminto", "nao ter fome", "encher minha fome" -> FEED.word;
            case "ficar rapido", "correr rapido", "correr mais rapido", "que eu fique rapido", "que eu corra mais rapido" -> SPEED.word;
            case "ficar forte", "mais forca", "ficar mais forte", "que eu fique forte", "que eu fique mais forte" -> STRENGTH.word;
            case "regenerar", "regenerar vida" -> REGENERATION.word;
            case "ficar resistente", "mais resistencia" -> RESISTANCE.word;
            case "mais pressa", "pressa para minerar" -> HASTE.word;
            case "pular alto", "pular mais alto", "saltar alto" -> JUMP.word;
            case "ficar invisivel", "me tornar invisivel", "que eu fique invisivel" -> INVISIBLE.word;
            default -> cleaned;
        };
        if (VisionAliases.cloneRequest(cleaned)) return CLONE;
        if (cleaned.equals("tirar fome") || cleaned.equals("encher fome")) return FEED;
        if (cleaned.equals("remover efeitos negativos")) return CLEANSE;
        if (cleaned.equals("consertar item") || cleaned.equals("reparar item")) return REPAIR;
        for (VisionAction action : values()) if (action.word.equals(cleaned)) return action;
        return null;
    }
}
