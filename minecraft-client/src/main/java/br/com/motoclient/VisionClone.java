package br.com.motoclient;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

/** A visual follower; it is not another player or a second inventory. */
public final class VisionClone extends PathAwareEntity {
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(VisionClone.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    public VisionClone(EntityType<? extends PathAwareEntity> type, World world) { super(type, world); }
    @Override protected void initDataTracker() { super.initDataTracker(); dataTracker.startTracking(OWNER, Optional.empty()); }
    public Optional<UUID> owner() { return dataTracker.get(OWNER); }
    public void setOwner(UUID owner) { dataTracker.set(OWNER, Optional.of(owner)); }
    @Override public void tick() {
        super.tick();
        if (world.isClient || age % 20 != 0) return;
        PlayerEntity player = owner().map(world::getPlayerByUuid).orElse(null);
        if (player == null || player.isSpectator()) { getNavigation().stop(); return; }
        double distance = squaredDistanceTo(player);
        if (distance > 9 && distance <= 256) getNavigation().startMovingTo(player, 1.0);
        else if (distance <= 4 || distance > 256) getNavigation().stop();
    }
    @Override protected void dropEquipment(DamageSource source, int lootingMultiplier, boolean allowDrops) {
        // Equipment is a visual snapshot, not a source of extra drops.
    }
    @Override public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        owner().ifPresent(id -> nbt.putUuid("VisionOwner", id));
    }
    @Override public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.containsUuid("VisionOwner")) setOwner(nbt.getUuid("VisionOwner"));
    }
}
