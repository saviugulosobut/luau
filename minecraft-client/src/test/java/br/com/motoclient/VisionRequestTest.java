package br.com.motoclient;

import org.junit.jupiter.api.Test;
import static br.com.motoclient.VisionRequest.Kind.*;
import static org.junit.jupiter.api.Assertions.*;

class VisionRequestTest {
    @Test void recognizesAccentsPolitenessAndNumericQuantities() {
        assertEquals(new VisionRequest(ITEM, "tochas", 16), VisionRequest.parse("  Me DÊ   16 tochas, por favor! "));
        assertEquals(new VisionRequest(MOB, "lobos", 2), VisionRequest.parse("Você pode invocar dois lobos?"));
        assertEquals(new VisionRequest(CLONE, "copias de mim", 3), VisionRequest.parse("Crie três cópias de mim"));
        assertEquals(new VisionRequest(CLONE, "outro de mim", 1), VisionRequest.parse("quero outro de mim"));
    }

    @Test void preservesExactNamesBeforeTryingSingularAndKeepsNamespacedIds() {
        var variants = VisionRequest.variants("tabuas de carvalho");
        assertEquals("tabuas de carvalho", variants.iterator().next());
        assertTrue(variants.contains("tabua de carvalho"));
        assertTrue(VisionRequest.variants("paes").contains("pao"));
        assertEquals(new VisionRequest(ITEM, "minecraft:oak_planks", 16),
                VisionRequest.parse("quero item 16 minecraft:oak_planks"));
        assertEquals(1, VisionRequest.variants("minecraft:oak_planks").size());
    }

    @Test void invalidQuantitiesAreNeverClampedToOne() {
        for (String number : new String[]{"0", "-2", "99999999999999999", "65"}) {
            assertFalse(VisionRequest.validCount(VisionRequest.parse(number + " tochas").count(), VisionRequest.ITEM_LIMIT));
        }
        assertFalse(VisionRequest.validCount(9, VisionRequest.ENTITY_LIMIT));
        assertTrue(VisionRequest.validCount(8, VisionRequest.ENTITY_LIMIT));
        assertTrue(VisionRequest.validCount(64, VisionRequest.ITEM_LIMIT));
    }

    @Test void newActionAliasesRemainExplicit() {
        assertEquals(VisionAction.WATER_BREATH, VisionAction.fromText("quero respirar debaixo da água"));
        assertEquals(VisionAction.DAWN, VisionAction.fromText("faça amanhecer"));
        assertEquals(VisionAction.CLEAR, VisionAction.fromText("pare de chover"));
        assertNull(VisionAction.fromText("não quero chuva"));
    }
}
