package br.com.motoclient;

import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CloneMissionTest {
    @Test void sweepPersistsTargetFilterProgressAndOriginalReturnPoint() {
        UUID target = UUID.randomUUID();
        CloneMission mission = new CloneMission(CloneOrder.SWEEP, new Vec3d(2.5, 64, -7.5), target, null,
                new Identifier("minecraft:diamond"));
        NbtCompound saved = mission.save();
        saved.putInt("Collected", 3);
        saved.putInt("Steps", 12);
        CloneMission loaded = CloneMission.load(saved);
        assertNotNull(loaded);
        assertFalse(loaded.isAvailable());
        assertEquals(saved, loaded.save());
        loaded.recall(new Vec3d(99, 80, 99));
        NbtCompound recalled = loaded.save();
        assertEquals(CloneOrder.RETURN.id, recalled.getInt("Order"));
        assertEquals(2.5, recalled.getDouble("X"));
        assertEquals(-7.5, recalled.getDouble("Z"));
    }

    @Test void olderSavedMissionsStillLoadWithoutSweepProgress() {
        NbtCompound old = new CloneMission(CloneOrder.COLLECT, Vec3d.ZERO, UUID.randomUUID(), null, null).save();
        old.remove("Collected");
        assertEquals(0, CloneMission.load(old).save().getInt("Collected"));
    }
}
