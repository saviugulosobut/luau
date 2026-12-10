package br.com.motoclient;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PowerProtocolTest {
    @Test void powerIdentifiersAreUniqueAndExistingIdsStayStable() {
        var ids = new HashSet<Integer>();
        for (AstroPower power : AstroPower.values()) {
            assertTrue(ids.add(power.id));
            assertSame(power, AstroPower.fromId(power.id));
            assertTrue(power.cooldownSeconds > 0);
        }
        assertSame(AstroPower.SPIN, AstroPower.fromId(5));
        assertSame(AstroPower.ONE_FOR_ALL, AstroPower.fromId(26));
        assertSame(AstroPower.FIRE_FIST, AstroPower.fromId(32));
        assertNull(AstroPower.fromId(33));
    }
}
