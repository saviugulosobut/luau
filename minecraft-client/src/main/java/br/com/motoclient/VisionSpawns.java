package br.com.motoclient;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.registry.Registry;

final class VisionSpawns {
    private VisionSpawns() { }

    private static boolean position(ServerPlayerEntity player, Entity entity) {
        ServerWorld world = player.getWorld();
        Direction facing = player.getHorizontalFacing();
        for (Direction direction : new Direction[]{facing, facing.rotateYClockwise(), facing.rotateYCounterclockwise(), facing.getOpposite()}) {
            for (int dy : new int[]{0, 1, -1}) {
                BlockPos pos = player.getBlockPos().offset(direction, 2).up(dy);
                entity.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYaw(), 0);
                if (world.getWorldBorder().contains(pos) && world.canPlayerModifyAt(player, pos) && world.isSpaceEmpty(entity)) return true;
            }
        }
        return false;
    }

    static void clonePlayer(ServerPlayerEntity player) {
        ServerWorld world = player.getWorld();
        UUID id = player.getUuid();
        int nearby = world.getEntitiesByClass(VisionClone.class, player.getBoundingBox().expand(32),
                clone -> clone.owner().map(id::equals).orElse(false)).size();
        if (nearby >= 3) { MotoMod.say(player, "Limite de 3 cópias próximas."); return; }
        VisionClone clone = MotoMod.CLONE_TYPE.create(world);
        if (clone == null || !position(player, clone)) { MotoMod.say(player, "Não há espaço livre para a cópia."); return; }
        clone.setOwner(id);
        clone.setPersistent();
        clone.setCustomName(new LiteralText(player.getGameProfile().getName() + " (cópia)"));
        clone.setCustomNameVisible(true);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            clone.equipStack(slot, player.getEquippedStack(slot).copy());
            clone.setEquipmentDropChance(slot, 0.0F);
        }
        if (world.spawnEntity(clone)) MotoMod.say(player, "Visionário criou uma cópia visual sua.");
        else MotoMod.say(player, "O servidor não conseguiu criar a cópia.");
    }

    static void mob(ServerPlayerEntity player, Identifier id) {
        ServerWorld world = player.getWorld();
        if (!"minecraft".equals(id.getNamespace()) || !Registry.ENTITY_TYPE.containsId(id)) {
            MotoMod.say(player, "Mob inválido."); return;
        }
        EntityType<?> type = Registry.ENTITY_TYPE.get(id);
        if (VisionMobSupport.icon(type) == null) { MotoMod.say(player, "Esse mob não está disponível no catálogo."); return; }
        Entity created = type.create(world);
        if (!(created instanceof MobEntity mob)) { MotoMod.say(player, "Esse tipo não é um mob disponível."); return; }
        if (!position(player, mob)) { MotoMod.say(player, "Não há espaço livre para o mob."); return; }
        mob.initialize(world, world.getLocalDifficulty(mob.getBlockPos()), SpawnReason.SPAWN_EGG, null, null);
        if (world.spawnEntity(mob)) MotoMod.say(player, "Visionário invocou: " + type.getName().getString());
        else MotoMod.say(player, "O servidor não conseguiu invocar o mob.");
    }
}
