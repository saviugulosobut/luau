package br.com.motoclient;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Used only on the server thread; entries are removed on disconnect. */
final class PowerCooldowns {
    private final Map<UUID, EnumMap<AstroPower, Long>> readyAt = new HashMap<>();
    long tryUse(UUID player, AstroPower power, long tick) {
        EnumMap<AstroPower, Long> times = readyAt.computeIfAbsent(player, ignored -> new EnumMap<>(AstroPower.class));
        Long ready = times.get(power);
        if (ready != null && ready > tick) return ready - tick;
        times.put(power, tick + power.cooldownSeconds * 20L);
        return 0;
    }
    void remove(UUID player) { readyAt.remove(player); }
}
