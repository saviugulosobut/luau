package br.com.motoclient;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MatterRulesTest {
    @Test void transformsOnlySupportedMaterials() {
        assertEquals("minecraft:iron_ore", MatterRules.target("minecraft:stone"));
        assertEquals("minecraft:sand", MatterRules.target("minecraft:dirt"));
        assertEquals("minecraft:glass", MatterRules.target("minecraft:sand"));
        assertEquals("minecraft:clay", MatterRules.target("minecraft:gravel"));
        assertNull(MatterRules.target("minecraft:bedrock"));
        assertNull(MatterRules.target("minecraft:chest"));
        assertNull(MatterRules.target("minecraft:air"));
    }
}
