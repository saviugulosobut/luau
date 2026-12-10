package br.com.motoclient;

import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.nbt.NbtList;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A visual follower; it is not another player or a second inventory. */
public final class VisionClone extends PathAwareEntity {
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(VisionClone.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private CloneMission mission;
    private final List<ItemStack> cargo = new ArrayList<>();

    public VisionClone(EntityType<? extends PathAwareEntity> type, World world) { super(type, world); }
    @Override protected void initDataTracker() { super.initDataTracker(); dataTracker.startTracking(OWNER, Optional.empty()); }
    public Optional<UUID> owner() { return dataTracker.get(OWNER); }
    public void setOwner(UUID owner) { dataTracker.set(OWNER, Optional.of(owner)); }
    @Override public void tick() {
        super.tick();
        if (world.isClient || (age + getId()) % 20 != 0) return;
        PlayerEntity player = owner().map(world::getPlayerByUuid).orElse(null);
        if (!(player instanceof ServerPlayerEntity serverPlayer) || !player.isAlive()
                || player.isSpectator() || !MotoMod.allowed(serverPlayer)) { getNavigation().stop(); return; }
        if (mission == null) follow(player);
        else mission.tick(this, serverPlayer);
    }
    void follow(PlayerEntity player) {
        double distance = squaredDistanceTo(player);
        if (distance > 9 && distance <= 256) getNavigation().startMovingTo(player, 1.0);
        else if (distance <= 4 || distance > 256) getNavigation().stop();
    }
    boolean availableForOrder() { return mission == null || mission.isAvailable(); }
    void assign(CloneOrder order, Vec3d home, UUID target, BlockPos block, Identifier filter) {
        getNavigation().stop();
        mission = new CloneMission(order, home, target, block, filter);
    }
    void recall(Vec3d home) {
        getNavigation().stop();
        if (mission == null) mission = new CloneMission(CloneOrder.WAIT, home, null, null, null);
        mission.recall(home);
    }
    void dismiss() { deliverAt(getPos()); discard(); }
    void carry(ItemStack stack) { if (!stack.isEmpty()) cargo.add(stack); }
    void deliverAt(Vec3d point) {
        for (ItemStack stack : cargo) {
            ItemEntity delivery = new ItemEntity(world, point.x, point.y + 0.1, point.z, stack);
            delivery.setVelocity(Vec3d.ZERO);
            delivery.setPickupDelay(10);
            world.spawnEntity(delivery);
        }
        cargo.clear();
    }
    @Override public void onDeath(DamageSource source) {
        if (!world.isClient) deliverAt(getPos());
        super.onDeath(source);
    }
    @Override protected void dropEquipment(DamageSource source, int lootingMultiplier, boolean allowDrops) {
        // Equipment is a visual snapshot, not a source of extra drops.
    }
    @Override public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        owner().ifPresent(id -> nbt.putUuid("VisionOwner", id));
        if (mission != null) nbt.put("VisionMission", mission.save());
        NbtList items = new NbtList();
        for (ItemStack stack : cargo) items.add(stack.writeNbt(new NbtCompound()));
        if (!items.isEmpty()) nbt.put("VisionCargo", items);
    }
    @Override public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.containsUuid("VisionOwner")) setOwner(nbt.getUuid("VisionOwner"));
        mission = nbt.contains("VisionMission") ? CloneMission.load(nbt.getCompound("VisionMission")) : null;
        cargo.clear();
        for (var item : nbt.getList("VisionCargo", 10)) carry(ItemStack.fromNbt((NbtCompound) item));
    }
}
