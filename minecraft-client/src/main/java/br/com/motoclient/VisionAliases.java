package br.com.motoclient;

import java.util.Map;

/** Unambiguous Portuguese/English names understood without a model or external service. */
final class VisionAliases {
    private static final Map<String, String> MOBS = Map.ofEntries(
            Map.entry("zumbi", "minecraft:zombie"), Map.entry("zombie", "minecraft:zombie"),
            Map.entry("esqueleto", "minecraft:skeleton"), Map.entry("skeleton", "minecraft:skeleton"),
            Map.entry("creeper", "minecraft:creeper"), Map.entry("vaca", "minecraft:cow"),
            Map.entry("cow", "minecraft:cow"), Map.entry("porco", "minecraft:pig"),
            Map.entry("ovelha", "minecraft:sheep"), Map.entry("galinha", "minecraft:chicken"),
            Map.entry("lobo", "minecraft:wolf"), Map.entry("gato", "minecraft:cat"),
            Map.entry("aldeao", "minecraft:villager"), Map.entry("enderman", "minecraft:enderman"),
            Map.entry("aranha", "minecraft:spider"), Map.entry("cavalo", "minecraft:horse"),
            Map.entry("coelho", "minecraft:rabbit"), Map.entry("abelha", "minecraft:bee"),
            Map.entry("axolote", "minecraft:axolotl"), Map.entry("golem de ferro", "minecraft:iron_golem"), Map.entry("golem de neve", "minecraft:snow_golem"),
            Map.entry("bruxa", "minecraft:witch"),
            Map.entry("afogado", "minecraft:drowned"), Map.entry("saqueador", "minecraft:pillager"),
            Map.entry("raposa", "minecraft:fox"), Map.entry("panda", "minecraft:panda"),
            Map.entry("cabra", "minecraft:goat"), Map.entry("golfinho", "minecraft:dolphin"),
            Map.entry("tartaruga", "minecraft:turtle"), Map.entry("papagaio", "minecraft:parrot"),
            Map.entry("morcego", "minecraft:bat"), Map.entry("lula", "minecraft:squid"),
            Map.entry("urso polar", "minecraft:polar_bear"), Map.entry("slime", "minecraft:slime"),
            Map.entry("zumbi aldeao", "minecraft:zombie_villager"), Map.entry("piglin", "minecraft:piglin"),
            Map.entry("golem", "minecraft:iron_golem"), Map.entry("coguvaca", "minecraft:mooshroom"),
            Map.entry("burro", "minecraft:donkey"), Map.entry("mula", "minecraft:mule"),
            Map.entry("lhama", "minecraft:llama"), Map.entry("peixe tropical", "minecraft:tropical_fish"),
            Map.entry("baiacu", "minecraft:pufferfish"), Map.entry("salmao", "minecraft:salmon"));
    private static final Map<String, String> ITEMS = Map.ofEntries(
            Map.entry("diamante", "minecraft:diamond"), Map.entry("pedra", "minecraft:stone"),
            Map.entry("ferro", "minecraft:iron_ingot"), Map.entry("ouro", "minecraft:gold_ingot"),
            Map.entry("esmeralda", "minecraft:emerald"), Map.entry("pao", "minecraft:bread"),
            Map.entry("maca", "minecraft:apple"), Map.entry("tridente", "minecraft:trident"),
            Map.entry("arco", "minecraft:bow"), Map.entry("escudo", "minecraft:shield"),
            Map.entry("elytra", "minecraft:elytra"), Map.entry("netherita", "minecraft:netherite_ingot"),
            Map.entry("tocha", "minecraft:torch"), Map.entry("flecha", "minecraft:arrow"),
            Map.entry("bloco de terra", "minecraft:dirt"), Map.entry("terra", "minecraft:dirt"),
            Map.entry("pedregulho", "minecraft:cobblestone"), Map.entry("carvao", "minecraft:coal"),
            Map.entry("tabua de carvalho", "minecraft:oak_planks"), Map.entry("tronco de carvalho", "minecraft:oak_log"),
            Map.entry("foguete", "minecraft:firework_rocket"), Map.entry("perola do ender", "minecraft:ender_pearl"),
            Map.entry("picareta de diamante", "minecraft:diamond_pickaxe"), Map.entry("picareta de ferro", "minecraft:iron_pickaxe"),
            Map.entry("bife", "minecraft:cooked_beef"), Map.entry("frango assado", "minecraft:cooked_chicken"),
            Map.entry("madeira de carvalho", "minecraft:oak_log"), Map.entry("cama vermelha", "minecraft:red_bed"),
            Map.entry("bau", "minecraft:chest"),
            Map.entry("bancada de trabalho", "minecraft:crafting_table"), Map.entry("fornalha", "minecraft:furnace"),
            Map.entry("balde de agua", "minecraft:water_bucket"), Map.entry("balde de lava", "minecraft:lava_bucket"),
            Map.entry("ender pearl", "minecraft:ender_pearl"), Map.entry("arco e flecha", "minecraft:bow"),
            Map.entry("espada de ferro", "minecraft:iron_sword"), Map.entry("espada de diamante", "minecraft:diamond_sword"));
    private VisionAliases() { }
    static String mob(String normalized) { return MOBS.get(normalized); }
    static String item(String normalized) { return ITEMS.get(normalized); }
    static boolean cloneRequest(String normalized) {
        return normalized.equals("outro de mim") || normalized.equals("outro eu")
                || normalized.equals("copia de mim") || normalized.equals("copia minha")
                || normalized.equals("clone") || normalized.equals("meu clone") || normalized.equals("clone de mim");
    }
}
