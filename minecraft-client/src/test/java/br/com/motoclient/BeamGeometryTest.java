package br.com.motoclient;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BeamGeometryTest {
    @Test void containsTargetsAheadWithinWidthAndRange() {
        assertTrue(BeamGeometry.contains(4, 0.5, 0, 1, 0, 0, 10, 1));
        assertTrue(BeamGeometry.contains(10, 1, 0, 1, 0, 0, 10, 1));
    }
    @Test void rejectsTargetsBehindOutsideOrBeyondBlock() {
        assertFalse(BeamGeometry.contains(-1, 0, 0, 1, 0, 0, 10, 1));
        assertFalse(BeamGeometry.contains(4, 1.1, 0, 1, 0, 0, 10, 1));
        assertFalse(BeamGeometry.contains(5, 0, 0, 1, 0, 0, 4, 1));
    }
}
