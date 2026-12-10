package br.com.motoclient;

import java.util.Map;

final class MatterRules {
    private static final Map<String, String> TARGETS = Map.of(
            "minecraft:stone", "minecraft:iron_ore",
            "minecraft:dirt", "minecraft:sand",
            "minecraft:sand", "minecraft:glass",
            "minecraft:gravel", "minecraft:clay");
    private MatterRules() { }
    static String target(String blockId) { return TARGETS.get(blockId); }
}
