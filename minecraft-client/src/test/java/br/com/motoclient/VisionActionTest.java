package br.com.motoclient;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VisionActionTest {
    @Test void stableIdsRoundTripAndInvalidIdsAreRejected() {
        for (VisionAction action : VisionAction.values()) assertEquals(action, VisionAction.fromId(action.id));
        assertNull(VisionAction.fromId(-1));
        assertNull(VisionAction.fromId(5));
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
        assertNull(VisionAction.fromText("qualquer coisa"));
    }
}
