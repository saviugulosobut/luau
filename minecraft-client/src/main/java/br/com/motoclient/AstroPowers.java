package br.com.motoclient;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import java.util.Comparator;

final class AstroPowers {
    private static final PowerCooldowns COOLDOWNS = new PowerCooldowns();
    private AstroPowers() { }

    static void register() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> COOLDOWNS.remove(handler.player.getUuid()));
        ServerPlayNetworking.registerGlobalReceiver(MotoMod.ASTRO_POWER, (server, player, handler, buffer, response) -> {
            int id = buffer.readVarInt();
            server.execute(() -> {
                AstroPower power = AstroPower.fromId(id);
                if (power == null) return;
                if (!MotoMod.allowed(player)) { MotoMod.say(player, "Apenas o dono ou um operador pode usar poderes."); return; }
                if (!player.isAlive() || player.isSpectator()) { MotoMod.say(player, "Não é possível usar poderes agora."); return; }
                if ((power == AstroPower.GETSUGA || power == AstroPower.SENBONZAKURA)
                        && !(player.getMainHandStack().getItem() instanceof SwordItem)) {
                    MotoMod.say(player, "Segure uma espada para usar " + power.name + ".");
                    return;
                }
                if (power == AstroPower.MATTER && targetTransmutation(player) == null) {
                    MotoMod.say(player, "Mire em pedra, terra, areia ou cascalho até 6 blocos.");
                    return;
                }
                long remaining = COOLDOWNS.tryUse(player.getUuid(), power, server.getTicks());
                if (remaining > 0) {
                    MotoMod.say(player, power.name + ": aguarde " + ((remaining + 19) / 20) + "s.");
                    return;
                }
                activate(player, power);
                MotoMod.say(player, power.name + " ativado!");
            });
        });
    }
    private static void effect(ServerPlayerEntity player, StatusEffect effect, int seconds, int amplifier) {
        player.addStatusEffect(new StatusEffectInstance(effect, seconds * 20, amplifier, false, false, true));
    }
    private static Block transmuted(Block block) {
        String target = MatterRules.target(Registry.BLOCK.getId(block).toString());
        return target == null ? null : Registry.BLOCK.get(new Identifier(target));
    }
    private static BlockHitResult targetTransmutation(ServerPlayerEntity player) {
        HitResult hit = player.raycast(6.0, 1.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) return null;
        BlockHitResult blockHit = (BlockHitResult) hit;
        BlockPos pos = blockHit.getBlockPos();
        if (transmuted(player.getWorld().getBlockState(pos).getBlock()) == null) return null;
        if (!player.getWorld().canPlayerModifyAt(player, pos)) return null;
        return blockHit;
    }
    private static void activate(ServerPlayerEntity player, AstroPower power) {
        switch (power) {
            case MOON -> {
                effect(player, StatusEffects.JUMP_BOOST, 15, 1);
                effect(player, StatusEffects.SLOW_FALLING, 15, 0);
            }
            case STARS -> effect(player, StatusEffects.NIGHT_VISION, 45, 0);
            case SATURN -> effect(player, StatusEffects.RESISTANCE, 20, 1);
            case COMET -> {
                Vec3d look = player.getRotationVec(1.0F);
                player.addVelocity(look.x * 1.1, Math.max(0.25, look.y * 1.1), look.z * 1.1);
                player.velocityModified = true;
            }
            case SPIN -> {
                Vec3d direction = player.getRotationVec(1.0F).normalize();
                Vec3d right = new Vec3d(-direction.z, 0, direction.x).normalize();
                if (right.lengthSquared() < 0.01) right = new Vec3d(1, 0, 0);
                Vec3d up = direction.crossProduct(right).normalize();
                Vec3d origin = player.getEyePos();
                ItemStackParticleEffect metal = new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(Items.IRON_NUGGET));
                for (int i = 0; i < 10; i++) {
                    double angle = i * 1.15;
                    Vec3d point = origin.add(direction.multiply(0.8 + i * 0.4))
                            .add(right.multiply(Math.cos(angle) * 0.3)).add(up.multiply(Math.sin(angle) * 0.3));
                    player.getWorld().spawnParticles(metal, point.x, point.y, point.z, 1, 0, 0, 0, 0);
                }
                player.getWorld().getEntitiesByClass(HostileEntity.class, player.getBoundingBox().expand(12), mob -> {
                    Vec3d toMob = mob.getPos().add(0, mob.getHeight() * 0.5, 0).subtract(player.getEyePos());
                    return mob.isAlive() && toMob.lengthSquared() <= 144 && toMob.normalize().dotProduct(direction) >= 0.9 && player.canSee(mob);
                }).stream().min(Comparator.comparingDouble(player::squaredDistanceTo)).ifPresent(mob -> {
                    mob.damage(DamageSource.player(player), 6.0F);
                    mob.takeKnockback(1.1, player.getX() - mob.getX(), player.getZ() - mob.getZ());
                    player.getWorld().spawnParticles(ParticleTypes.CRIT, mob.getX(), mob.getY() + 0.8, mob.getZ(), 8, 0.2, 0.3, 0.2, 0.05);
                });
            }
            case MATTER -> {
                BlockHitResult target = targetTransmutation(player);
                if (target != null) {
                    BlockPos pos = target.getBlockPos();
                    Block replacement = transmuted(player.getWorld().getBlockState(pos).getBlock());
                    if (replacement != null) player.getWorld().setBlockState(pos, replacement.getDefaultState());
                }
            }
            case TIME -> {
                int affected = 0;
                for (HostileEntity mob : player.getWorld().getEntitiesByClass(HostileEntity.class,
                        player.getBoundingBox().expand(8), entity -> entity.isAlive() && entity.squaredDistanceTo(player) <= 64)) {
                    mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 3));
                    if (++affected >= 12) break;
                }
            }
            case NEBULA -> {
                effect(player, StatusEffects.SPEED, 12, 1);
                effect(player, StatusEffects.REGENERATION, 12, 0);
            }
            case BLACK_HOLE -> {
                int affected = 0;
                for (HostileEntity mob : player.getWorld().getEntitiesByClass(HostileEntity.class,
                        player.getBoundingBox().expand(8), entity -> entity.isAlive() && entity.squaredDistanceTo(player) <= 64)) {
                    Vec3d pull = player.getPos().subtract(mob.getPos());
                    if (pull.lengthSquared() > 1) {
                        Vec3d impulse = pull.normalize().multiply(0.65);
                        mob.addVelocity(impulse.x, Math.max(0.1, impulse.y), impulse.z);
                        mob.velocityModified = true;
                    }
                    if (++affected >= 12) break;
                }
            }
            case ZERO_GRAVITY -> {
                int affected = 0;
                for (HostileEntity mob : player.getWorld().getEntitiesByClass(HostileEntity.class,
                        player.getBoundingBox().expand(8), entity -> entity.isAlive() && entity.squaredDistanceTo(player) <= 64)) {
                    mob.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 60, 0));
                    mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 140, 0));
                    if (++affected >= 12) break;
                }
            }
            case ECLIPSE -> {
                effect(player, StatusEffects.INVISIBILITY, 20, 0);
                effect(player, StatusEffects.NIGHT_VISION, 20, 0);
            }
            case SOLAR_CLOAK -> {
                effect(player, StatusEffects.ABSORPTION, 20, 1);
                effect(player, StatusEffects.FIRE_RESISTANCE, 20, 0);
            }
            case NEPTUNE -> {
                effect(player, StatusEffects.WATER_BREATHING, 30, 0);
                effect(player, StatusEffects.DOLPHINS_GRACE, 30, 0);
            }
            case METEORS -> {
                Vec3d target = player.raycast(12.0, 1.0F, false).getPos();
                var area = new net.minecraft.util.math.Box(target, target).expand(4);
                int affected = 0;
                for (HostileEntity mob : player.getWorld().getEntitiesByClass(HostileEntity.class, area,
                        entity -> entity.isAlive() && entity.squaredDistanceTo(target) <= 16)) {
                    mob.damage(DamageSource.player(player), 5.0F);
                    if (++affected >= 12) break;
                }
                player.getWorld().spawnParticles(ParticleTypes.FLAME, target.x, target.y + 1, target.z,
                        12, 1.0, 1.0, 1.0, 0.02);
            }
            case STAR_PLATINUM, GETSUGA, SENBONZAKURA, RASENGAN, CHIDORI, KAMEHAMEHA,
                    KAIOKEN, DOMAIN, BLACK_FLASH, PISTOL, GEAR_SECOND, ONE_FOR_ALL, SHINRA, HOLLOW_PURPLE,
                    AMATERASU, ICE_AGE, SUSANOO, FIRE_FIST -> AnimePowers.activate(player, power);
            case SUN -> {
                int affected = 0;
                for (HostileEntity mob : player.getWorld().getEntitiesByClass(HostileEntity.class,
                        player.getBoundingBox().expand(6), entity -> entity.isAlive() && entity.squaredDistanceTo(player) <= 36)) {
                    mob.damage(DamageSource.player(player), 4.0F);
                    if (++affected >= 12) break;
                }
            }
        }
        player.getWorld().spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1,
                player.getZ(), 8, 0.5, 0.5, 0.5, 0.02);
    }
}
