package br.com.motoclient;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VisionActionTest {
    @Test void stableIdsRoundTripAndInvalidIdsAreRejected() {
        for (VisionAction action : VisionAction.values()) assertEquals(action, VisionAction.fromId(action.id));
        assertNull(VisionAction.fromId(-1));
        assertEquals(VisionAction.CLONE, VisionAction.fromId(5));
        assertEquals(VisionAction.FEED, VisionAction.fromId(6));
        assertEquals(VisionAction.SPEED, VisionAction.fromId(18));
        assertNull(VisionAction.fromId(25));
    }
    @Test void cloneAndAliasesAreExplicitAndUnambiguous() {
        assertTrue(VisionAliases.cloneRequest("outro de mim"));
        assertTrue(VisionAliases.cloneRequest("meu clone"));
        assertEquals(VisionAction.CLONE, VisionAction.fromText("quero outro eu"));
        assertEquals(VisionAction.CLONE, VisionAction.fromText("crie uma cópia minha"));
        assertFalse(VisionAliases.cloneRequest("copia de outra pessoa"));
        assertEquals("minecraft:diamond", VisionAliases.item("diamante"));
        assertEquals("minecraft:zombie", VisionAliases.mob("zumbi"));
        assertEquals("minecraft:polar_bear", VisionAliases.mob(ImaginationText.normalize("invocar um urso polar")));
        assertEquals("minecraft:apple", VisionAliases.item(ImaginationText.normalize("me dê uma maçã")));
        assertNull(VisionAliases.item("comando desconhecido"));
        assertNull(VisionAliases.mob("comando desconhecido"));
    }
    @Test void recognizesSupportedWordsAndRejectsUnknownPhrases() {
        assertEquals(VisionAction.DAY, VisionAction.fromText("  DIA "));
        assertEquals(VisionAction.RAIN, VisionAction.fromText("ChUvA"));
        assertEquals(VisionAction.HEAL, VisionAction.fromText("curar"));
        assertEquals(VisionAction.DAY, VisionAction.fromText("Eu imagino o dia"));
        assertEquals(VisionAction.RAIN, VisionAction.fromText("quero chuva"));
        assertEquals(VisionAction.HEAL, VisionAction.fromText("quero me curar"));
        assertEquals("diamante", ImaginationText.normalize("Eu imagino um diamante"));
        assertEquals("pocao", ImaginationText.normalize("poção"));
        assertEquals("minecraft:diamond", ImaginationText.normalize("minecraft:diamond"));
        assertEquals(VisionAction.CLONE, VisionAction.fromText("quero outro de mim"));
        assertEquals(VisionAction.CLONE, VisionAction.fromText("imagino uma cópia de mim"));
        assertEquals(VisionAction.FEED, VisionAction.fromText("quero tirar fome"));
        assertEquals(VisionAction.CLEANSE, VisionAction.fromText("remover efeitos negativos"));
        assertEquals(VisionAction.REPAIR, VisionAction.fromText("consertar item"));
        assertEquals("minecraft:zombie", VisionAliases.mob(ImaginationText.normalize("quero um zumbi")));
        assertEquals("minecraft:diamond", VisionAliases.item(ImaginationText.normalize("quero um diamante")));
        assertNull(VisionAliases.mob("um dragao"));
        assertNull(VisionAction.fromText("qualquer coisa"));
    }
}
