package br.com.motoclient;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CloneOrderTest {
    @Test void acceptsPortuguesePhrasesAndPreservesTargetIds() {
        assertEquals(new CloneOrder.Request(CloneOrder.HUNT, "zumbi"), CloneOrder.parse("Quero caçar zumbi"));
        assertEquals(new CloneOrder.Request(CloneOrder.MINE, "minecraft:stone"), CloneOrder.parse("minerar minecraft:stone"));
        assertEquals(new CloneOrder.Request(CloneOrder.GUARD, ""), CloneOrder.parse("proteger"));
        assertEquals(new CloneOrder.Request(CloneOrder.RETURN, ""), CloneOrder.parse("voltar"));
        assertEquals(new CloneOrder.Request(CloneOrder.SWEEP, "diamante"), CloneOrder.parse("varrer diamante"));
        assertEquals(CloneOrder.SWEEP, CloneOrder.fromId(8));
    }

    @Test void rejectsUnsupportedOrdersAndUnexpectedArguments() {
        assertNull(CloneOrder.parse("quero outro de mim"));
        assertNull(CloneOrder.parse("proteger jogador"));
        assertNull(CloneOrder.parse("dispensar jogador"));
        assertNull(CloneOrder.fromId(255));
    }
}
