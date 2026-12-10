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
        assertNull(VisionAction.fromText("qualquer coisa"));
    }
}
