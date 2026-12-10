package br.com.motoclient;

import java.util.Comparator;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Minecraft adaptations: attacks target hostile mobs and leave blocks unchanged. */
final class AnimePowers {
    private AnimePowers() { }

    private static void effect(ServerPlayerEntity player, StatusEffect effect, int seconds, int amplifier) {
        player.addStatusEffect(new StatusEffectInstance(effect, seconds * 20, amplifier, false, false, true));
    }

    /** Hits visible targets in a narrow line; a block ends the line. */
    private static void strike(ServerPlayerEntity player, double range, double width, float damage, int maxTargets, DefaultParticleType particle) {
        strike(player, range, width, damage, maxTargets, particle, 0);
    }

    private static void strike(ServerPlayerEntity player, double range, double width, float damage, int maxTargets, DefaultParticleType particle, int fireSeconds) {
        Vec3d origin = player.getEyePos();
        Vec3d direction = player.getRotationVec(1.0F).normalize();
        double visibleRange = origin.distanceTo(player.raycast(range, 1.0F, false).getPos());
        for (int i = 1; i <= 10; i++) {
            Vec3d point = origin.add(direction.multiply(visibleRange * i / 10.0));
            player.getWorld().spawnParticles(particle, point.x, point.y, point.z, 1, 0, 0, 0, 0);
        }
        player.getWorld().getEntitiesByClass(HostileEntity.class, player.getBoundingBox().expand(range), mob -> {
            Vec3d offset = mob.getPos().add(0, mob.getHeight() * 0.5, 0).subtract(origin);
            return mob.isAlive() && BeamGeometry.contains(offset.x, offset.y, offset.z,
                    direction.x, direction.y, direction.z, visibleRange, width) && player.canSee(mob);
        }).stream().sorted(Comparator.comparingDouble(player::squaredDistanceTo)).limit(maxTargets)
          .forEach(mob -> {
              mob.damage(DamageSource.player(player), damage);
              if (fireSeconds > 0) mob.setOnFireFor(fireSeconds);
              mob.takeKnockback(0.8, player.getX() - mob.getX(), player.getZ() - mob.getZ());
          });
    }

    private static void area(ServerPlayerEntity player, boolean domain) {
        int count = 0;
        for (HostileEntity mob : player.getWorld().getEntitiesByClass(HostileEntity.class,
                player.getBoundingBox().expand(6), e -> e.isAlive() && e.squaredDistanceTo(player) <= 36)) {
            if (domain) {
                mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 10));
                mob.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 3));
            } else {
                mob.damage(DamageSource.player(player), 6.0F);
            }
            if (++count >= 12) break;
        }
        player.getWorld().spawnParticles(domain ? ParticleTypes.SMOKE : ParticleTypes.DRAGON_BREATH, player.getX(), player.getY() + 1,
                player.getZ(), 12, 1.5, 0.6, 1.5, 0.02);
    }

    static void activate(ServerPlayerEntity player, AstroPower power) {
        switch (power) {
            case STAR_PLATINUM -> strike(player, 3.5, 1.0, 10.0F, 1, ParticleTypes.SWEEP_ATTACK);
            case GETSUGA -> strike(player, 14, 1.0, 8.0F, 6, ParticleTypes.SOUL_FIRE_FLAME);
            case SENBONZAKURA -> area(player, false);
            case RASENGAN -> strike(player, 3.5, 0.9, 8.0F, 1, ParticleTypes.SOUL_FIRE_FLAME);
            case CHIDORI -> {
                strike(player, 6, 0.9, 8.0F, 1, ParticleTypes.ELECTRIC_SPARK);
                Vec3d look = player.getRotationVec(1.0F);
                player.addVelocity(look.x * 0.65, Math.max(0.1, look.y * 0.3), look.z * 0.65);
                player.velocityModified = true;
            }
            case KAMEHAMEHA -> strike(player, 16, 1.0, 9.0F, 8, ParticleTypes.SOUL_FIRE_FLAME);
            case KAIOKEN -> {
                effect(player, StatusEffects.STRENGTH, 10, 1);
                effect(player, StatusEffects.SPEED, 10, 1);
                if (player.getHealth() > 2.0F) player.damage(DamageSource.MAGIC, 1.0F);
            }
            case DOMAIN -> area(player, true);
            case BLACK_FLASH -> strike(player, 3.5, 0.8, 12.0F, 1, ParticleTypes.SMOKE);
            case PISTOL -> strike(player, 8, 0.8, 6.0F, 1, ParticleTypes.CRIT);
            case GEAR_SECOND -> effect(player, StatusEffects.SPEED, 15, 2);
            case ONE_FOR_ALL -> {
                effect(player, StatusEffects.STRENGTH, 12, 1);
                effect(player, StatusEffects.SPEED, 12, 1);
                effect(player, StatusEffects.JUMP_BOOST, 12, 1);
            }
            case SHINRA -> {
                int count = 0;
                for (HostileEntity mob : player.getWorld().getEntitiesByClass(HostileEntity.class,
                        player.getBoundingBox().expand(7), e -> e.isAlive() && e.squaredDistanceTo(player) <= 49 && player.canSee(e))) {
                    mob.takeKnockback(1.5, player.getX() - mob.getX(), player.getZ() - mob.getZ());
                    if (++count >= 12) break;
                }
                player.getWorld().spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1,
                        player.getZ(), 12, 1.5, 0.5, 1.5, 0.02);
            }
            case HOLLOW_PURPLE -> strike(player, 18, 1.2, 14.0F, 8, ParticleTypes.DRAGON_BREATH);
            case AMATERASU -> strike(player, 15, 0.8, 4.0F, 1, ParticleTypes.SMOKE, 8);
            case FIRE_FIST -> strike(player, 12, 1.3, 7.0F, 6, ParticleTypes.FLAME, 4);
            case ICE_AGE -> {
                int count = 0;
                for (HostileEntity mob : player.getWorld().getEntitiesByClass(HostileEntity.class,
                        player.getBoundingBox().expand(7), e -> e.isAlive() && e.squaredDistanceTo(player) <= 49)) {
                    mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 4));
                    if (++count >= 12) break;
                }
                player.getWorld().spawnParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1,
                        player.getZ(), 12, 1.5, 0.5, 1.5, 0.02);
            }
            case SUSANOO -> {
                effect(player, StatusEffects.RESISTANCE, 15, 2);
                effect(player, StatusEffects.ABSORPTION, 15, 1);
            }
            default -> throw new IllegalArgumentException("Not an anime power: " + power);
        }
    }
}
