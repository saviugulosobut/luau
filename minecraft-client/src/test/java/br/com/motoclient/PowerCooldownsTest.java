package br.com.motoclient;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class PowerCooldownsTest {
    @Test void cooldownExpiresAndDoesNotLeakAcrossPowersOrPlayers() {
        PowerCooldowns cooldowns = new PowerCooldowns();
        UUID player = UUID.randomUUID(), another = UUID.randomUUID();
        assertEquals(0, cooldowns.tryUse(player, AstroPower.MOON, 0));
        assertEquals(500, cooldowns.tryUse(player, AstroPower.MOON, 0));
        assertEquals(1, cooldowns.tryUse(player, AstroPower.MOON, 499));
        assertEquals(0, cooldowns.tryUse(another, AstroPower.MOON, 1));
        assertEquals(0, cooldowns.tryUse(player, AstroPower.STARS, 1));
        assertEquals(0, cooldowns.tryUse(player, AstroPower.MOON, 500));
    }
    @Test void disconnectClearsPlayerCooldowns() {
        PowerCooldowns cooldowns = new PowerCooldowns(); UUID player = UUID.randomUUID();
        cooldowns.tryUse(player, AstroPower.SUN, 100);
        cooldowns.remove(player);
        assertEquals(0, cooldowns.tryUse(player, AstroPower.SUN, 101));
    }
    @Test void rejectsUnknownProtocolIds() {
        for (AstroPower power : AstroPower.values()) assertEquals(power, AstroPower.fromId(power.id));
        assertNull(AstroPower.fromId(-1));
        assertNull(AstroPower.fromId(9));
        assertNull(AstroPower.fromId(Integer.MAX_VALUE));
    }
}
