package br.com.motoclient;

import java.util.UUID;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;

final class CloneMission {
    private static final int MAX_STEPS = 90;
    private static final int GUARD_STEPS = 30;
    private static final int MAX_SWEEP_STACKS = 8;
    private static final double HOME_RADIUS_SQUARED = 4.0;
    private CloneOrder order;
    private Vec3d home;
    private UUID target;
    private BlockPos block;
    private Identifier filter;
    private int steps;
    private int collected;
    private String result = "";

    CloneMission(CloneOrder order, Vec3d home, UUID target, BlockPos block, Identifier filter) {
        this.order = order;
        this.home = home;
        this.target = target;
        this.block = block;
        this.filter = filter;
    }

    boolean isAvailable() { return order == CloneOrder.FOLLOW || order == CloneOrder.WAIT; }

    void recall(Vec3d fallback) {
        if (order == CloneOrder.FOLLOW || order == CloneOrder.WAIT) home = fallback;
        returning("Ordem de retorno concluída.");
    }

    private void returning(String message) {
        order = CloneOrder.RETURN;
        steps = 0;
        target = null;
        block = null;
        result = message;
    }

    void tick(VisionClone clone, ServerPlayerEntity owner) {
        ServerWorld world = owner.getWorld();
        if (order == CloneOrder.FOLLOW) { clone.follow(owner); return; }
        if (order == CloneOrder.WAIT) { clone.getNavigation().stop(); return; }
        if (order == CloneOrder.RETURN) {
            if (clone.squaredDistanceTo(home) <= HOME_RADIUS_SQUARED) {
                clone.deliverAt(home);
                MotoMod.say(owner, result + " Clone de volta ao ponto da ordem.");
            } else if (++steps < MAX_STEPS && world.isChunkLoaded(new BlockPos(home))) {
                move(clone, home);
                return;
            } else {
                clone.deliverAt(clone.getPos());
                MotoMod.say(owner, result + " O clone não encontrou caminho de volta. Veja onde ele parou.");
            }
            order = CloneOrder.WAIT;
            clone.getNavigation().stop();
            return;
        }
        if (++steps >= (order == CloneOrder.GUARD ? GUARD_STEPS : MAX_STEPS)) {
            returning(order == CloneOrder.GUARD ? "Proteção encerrada." : "Tempo da missão esgotado.");
            return;
        }

        Entity goal = target == null ? null : world.getEntity(target);
        switch (order) {
            case COLLECT -> {
                if (!(goal instanceof ItemEntity item) || !item.isAlive() || item.getStack().isEmpty()) {
                    returning("O item não está mais disponível.");
                } else if (clone.squaredDistanceTo(item) <= 2.25 && clone.canSee(item)) {
                    clone.carry(item.getStack().copy());
                    item.discard();
                    returning("Item coletado.");
                } else move(clone, item.getPos());
            }
            case SWEEP -> {
                if (!(goal instanceof ItemEntity item) || !item.isAlive() || item.getStack().isEmpty()) {
                    ItemEntity next = CloneOrders.nearestItem(world, home, clone, filter);
                    if (next == null) returning("Coleta múltipla concluída: " + collected + " pilha(s).");
                    else target = next.getUuid();
                } else if (clone.squaredDistanceTo(item) <= 2.25 && clone.canSee(item)) {
                    clone.carry(item.getStack().copy());
                    item.discard();
                    collected++;
                    target = null;
                    if (collected >= MAX_SWEEP_STACKS) returning("Coleta múltipla concluída: " + collected + " pilha(s).");
                } else move(clone, item.getPos());
            }
            case MINE -> mine(clone, owner, world);
            case HUNT -> {
                if (!(goal instanceof HostileEntity mob) || !mob.isAlive()) returning("Caçada encerrada.");
                else fight(clone, mob);
            }
            case GUARD -> {
                HostileEntity threat = owner.getAttacker() instanceof HostileEntity attacker
                        && attacker.isAlive() && attacker.getWorld() == world && attacker.squaredDistanceTo(owner) <= 64
                        ? attacker : CloneOrders.nearestHostile(owner, 8, null);
                if (threat == null) clone.follow(owner);
                else fight(clone, threat);
            }
            default -> { }
        }
    }

    private void mine(VisionClone clone, ServerPlayerEntity owner, ServerWorld world) {
        if (block == null || !world.isChunkLoaded(block)) { returning("Bloco indisponível."); return; }
        BlockState state = world.getBlockState(block);
        if (filter != null && !Registry.BLOCK.getId(state.getBlock()).equals(filter)) {
            returning("O bloco mudou."); return;
        }
        var hit = world.raycast(new net.minecraft.world.RaycastContext(clone.getEyePos(), Vec3d.ofCenter(block),
                net.minecraft.world.RaycastContext.ShapeType.OUTLINE, net.minecraft.world.RaycastContext.FluidHandling.NONE, clone));
        if (!CloneOrders.canMine(owner, block, state)) {
            returning("O clone não conseguiu minerar o bloco.");
            return;
        }
        if (clone.squaredDistanceTo(Vec3d.ofCenter(block)) > 8 || !hit.getBlockPos().equals(block)) {
            move(clone, Vec3d.ofBottomCenter(block));
            return;
        }
        if (!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(world, owner, block, state, null)) {
            PlayerBlockBreakEvents.CANCELED.invoker().onBlockBreakCanceled(world, owner, block, state, null);
            returning("O servidor não permitiu minerar o bloco.");
            return;
        }
        ItemStack tool = owner.getMainHandStack();
        var drops = Block.getDroppedStacks(state, world, block, null, clone, tool);
        if (!world.breakBlock(block, false, clone)) { returning("O bloco não pôde ser minerado."); return; }
        if (!owner.isCreative()) tool.postMine(world, state, block, owner);
        PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(world, owner, block, state, null);
        drops.forEach(clone::carry);
        returning("Bloco minerado.");
    }

    private static void fight(VisionClone clone, HostileEntity mob) {
        if (clone.squaredDistanceTo(mob) <= 6.25 && clone.canSee(mob)) {
            clone.getNavigation().stop();
            clone.swingHand(net.minecraft.util.Hand.MAIN_HAND);
            clone.tryAttack(mob);
        } else move(clone, mob.getPos());
    }

    private static void move(VisionClone clone, Vec3d point) {
        clone.getNavigation().startMovingTo(point.x, point.y, point.z, 1.15);
    }

    NbtCompound save() {
        var nbt = new NbtCompound();
        nbt.putInt("Order", order.id);
        nbt.putDouble("X", home.x);
        nbt.putDouble("Y", home.y);
        nbt.putDouble("Z", home.z);
        nbt.putInt("Steps", steps);
        nbt.putInt("Collected", collected);
        nbt.putString("Result", result);
        if (target != null) nbt.putUuid("Target", target);
        if (block != null) nbt.putLong("Block", block.asLong());
        if (filter != null) nbt.putString("Filter", filter.toString());
        return nbt;
    }

    static CloneMission load(NbtCompound nbt) {
        CloneOrder order = CloneOrder.fromId(nbt.getInt("Order"));
        if (order == null || order == CloneOrder.DISMISS) return null;
        CloneMission mission = new CloneMission(order, new Vec3d(nbt.getDouble("X"), nbt.getDouble("Y"), nbt.getDouble("Z")),
                nbt.containsUuid("Target") ? nbt.getUuid("Target") : null,
                nbt.contains("Block") ? BlockPos.fromLong(nbt.getLong("Block")) : null,
                nbt.contains("Filter") ? Identifier.tryParse(nbt.getString("Filter")) : null);
        mission.steps = nbt.getInt("Steps");
        mission.collected = nbt.getInt("Collected");
        mission.result = nbt.getString("Result");
        return mission;
    }
}
