package br.com.motoclient;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;

final class CloneOrders {
    static final Identifier CHANNEL = new Identifier("motoclient", "clone_order");
    private static final int RANGE = 24;

    private CloneOrders() { }

    static void register() {
        ServerPlayNetworking.registerGlobalReceiver(CHANNEL, (server, player, handler, buffer, response) -> {
            if (!buffer.isReadable()) return;
            CloneOrder order = CloneOrder.fromId(buffer.readUnsignedByte());
            if (order == null || buffer.readableBytes() > 324) return;
            Identifier filter;
            try {
                String value = buffer.readString(80);
                filter = value.isEmpty() ? null : Identifier.tryParse(value);
                if ((!value.isEmpty() && filter == null) || buffer.isReadable() || (filter != null && !order.acceptsTarget)) return;
            } catch (RuntimeException invalidPacket) {
                return;
            }
            server.execute(() -> assign(player, order, filter));
        });
    }

    private static void assign(ServerPlayerEntity player, CloneOrder order, Identifier filter) {
        if (!MotoMod.allowed(player) || !player.isAlive() || player.isSpectator()) return;
        ServerWorld world = player.getWorld();
        UUID owner = player.getUuid();
        List<VisionClone> copies = world.getEntitiesByClass(VisionClone.class, player.getBoundingBox().expand(RANGE),
                clone -> clone.isAlive() && clone.squaredDistanceTo(player) <= RANGE * RANGE
                        && clone.owner().filter(owner::equals).isPresent());
        if (copies.isEmpty()) { MotoMod.say(player, "Nenhum clone seu por perto."); return; }
        if (order == CloneOrder.DISMISS || order == CloneOrder.RETURN) {
            for (VisionClone clone : copies) {
                if (order == CloneOrder.DISMISS) clone.dismiss();
                else clone.recall(player.getPos());
            }
            MotoMod.say(player, order == CloneOrder.DISMISS ? "Clones próximos dispensados." : "Clones próximos chamados de volta.");
            return;
        }

        VisionClone clone = copies.stream().filter(VisionClone::availableForOrder)
                .min(Comparator.comparingDouble(player::squaredDistanceTo)).orElse(null);
        if (clone == null) { MotoMod.say(player, "Todos os clones próximos já estão em missão."); return; }
        BlockPos block = null;
        UUID target = null;
        switch (order) {
            case COLLECT, SWEEP -> {
                ItemEntity item = nearestItem(world, player.getPos(), clone, filter);
                if (item == null) { MotoMod.say(player, "Nenhum item assim no chão por perto."); return; }
                target = item.getUuid();
            }
            case MINE -> {
                block = findBlock(player, filter);
                if (block == null) { MotoMod.say(player, "Mire em um bloco minerável ou indique o material (até 12 blocos)."); return; }
            }
            case HUNT -> {
                HostileEntity mob = nearestHostile(player, RANGE, filter);
                if (mob == null) { MotoMod.say(player, "Nenhum monstro assim por perto."); return; }
                target = mob.getUuid();
            }
            default -> { }
        }
        Identifier expectedBlock = block == null ? (order == CloneOrder.SWEEP ? filter : null)
                : Registry.BLOCK.getId(world.getBlockState(block).getBlock());
        clone.assign(order, player.getPos(), target, block, expectedBlock);
        MotoMod.say(player, "Ordem recebida: " + order.verb + ".");
    }

    static ItemEntity nearestItem(ServerWorld world, net.minecraft.util.math.Vec3d origin, VisionClone clone, Identifier filter) {
        return world.getEntitiesByClass(ItemEntity.class, new net.minecraft.util.math.Box(origin, origin).expand(RANGE),
                        item -> item.isAlive() && !item.getStack().isEmpty() && item.squaredDistanceTo(origin) <= RANGE * RANGE
                                && (filter == null || Registry.ITEM.getId(item.getStack().getItem()).equals(filter)))
                .stream().min(Comparator.comparingDouble(clone::squaredDistanceTo)).orElse(null);
    }

    static HostileEntity nearestHostile(ServerPlayerEntity player, int radius, Identifier filter) {
        return player.getWorld().getEntitiesByClass(HostileEntity.class, player.getBoundingBox().expand(radius),
                        mob -> mob.isAlive() && mob.squaredDistanceTo(player) <= radius * radius
                                && (filter == null || Registry.ENTITY_TYPE.getId(mob.getType()).equals(filter)))
                .stream().min(Comparator.comparingDouble(player::squaredDistanceTo)).orElse(null);
    }

    static boolean canMine(ServerPlayerEntity player, BlockPos pos, BlockState state) {
        ServerWorld world = player.getWorld();
        ItemStack tool = player.getMainHandStack();
        return player.getAbilities().allowModifyWorld && world.canPlayerModifyAt(player, pos)
                && !state.isAir() && state.getHardness(world, pos) >= 0 && state.getFluidState().isEmpty()
                && !state.hasBlockEntity() && (!state.isToolRequired() || tool.isSuitableFor(state));
    }

    private static BlockPos findBlock(ServerPlayerEntity player, Identifier filter) {
        ServerWorld world = player.getWorld();
        HitResult hit = player.raycast(12, 1, false);
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if ((filter == null || Registry.BLOCK.getId(state.getBlock()).equals(filter)) && canMine(player, pos, state)) return pos;
        }
        if (filter == null) return null;
        BlockPos center = player.getBlockPos();
        BlockPos best = null;
        double nearest = 145;
        for (BlockPos pos : BlockPos.iterate(center.add(-12, -4, -12), center.add(12, 4, 12))) {
            double distance = pos.getSquaredDistance(center);
            if (distance >= nearest || !world.isChunkLoaded(pos)) continue;
            BlockState state = world.getBlockState(pos);
            if (!Registry.BLOCK.getId(state.getBlock()).equals(filter) || !canMine(player, pos, state)) continue;
            // Prefer exposed blocks so the clone has a face it can approach.
            for (net.minecraft.util.math.Direction side : net.minecraft.util.math.Direction.values()) {
                if (world.getBlockState(pos.offset(side)).isAir()) {
                    nearest = distance; best = pos.toImmutable(); break;
                }
            }
        }
        return best;
    }
}
