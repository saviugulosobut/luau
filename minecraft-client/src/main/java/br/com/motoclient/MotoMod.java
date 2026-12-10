package br.com.motoclient;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public final class MotoMod implements ModInitializer {
    public static final Identifier DUPLICATE = new Identifier("motoclient", "duplicate");
    public static final Identifier ASTRO_POWER = new Identifier("motoclient", "astro_power");
    public static final EntityType<VisionClone> CLONE_TYPE = Registry.register(Registry.ENTITY_TYPE,
            new Identifier("motoclient", "vision_clone"), FabricEntityTypeBuilder.create(SpawnGroup.MISC, VisionClone::new)
                    .dimensions(EntityDimensions.fixed(0.6F, 1.8F)).trackRangeBlocks(48).trackedUpdateRate(3).build());
    public static final Identifier SUMMON_MOB = new Identifier("motoclient", "summon_mob");
    public static final Identifier VISIONARY = new Identifier("motoclient", "visionary");
    public static final Identifier VISION_ACTION = new Identifier("motoclient", "vision_action");
    public static final Identifier GIVE_BLOCK = new Identifier("motoclient", "give_block");

    static boolean allowed(ServerPlayerEntity player) {
        return player.getServer().isHost(player.getGameProfile()) || player.hasPermissionLevel(2);
    }
    static void say(ServerPlayerEntity player, String text) {
        player.sendMessage(new LiteralText("§b[Moto] §f" + text), false);
    }
    @Override public void onInitialize() {
        FabricDefaultAttributeRegistry.register(CLONE_TYPE, MobEntity.createMobAttributes()
                .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0));
        AstroPowers.register();
        CloneOrders.register();
        VisionDelivery.register();
        ServerPlayNetworking.registerGlobalReceiver(SUMMON_MOB, (server, player, handler, buffer, response) -> {
            Identifier id = buffer.readIdentifier();
            server.execute(() -> {
                if (!allowed(player)) { say(player, "Apenas o dono ou um operador pode invocar mobs."); return; }
                VisionSpawns.mob(player, id);
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(DUPLICATE, (server, player, handler, buffer, response) ->
            server.execute(() -> {
                if (!allowed(player)) { say(player, "Apenas o dono do mundo ou um operador pode duplicar."); return; }
                ItemStack held = player.getMainHandStack();
                if (held.isEmpty()) { say(player, "Segure um item na mão principal."); return; }
                int original = held.getCount();
                if (original > held.getMaxCount()) { say(player, "Pilha inválida."); return; }
                DuplicationPlan plan = DuplicationPlan.forStack(original, held.getMaxCount());
                held.increment(plan.addedToHand());
                int overflow = plan.overflow();
                if (overflow > 0) {
                    ItemStack extra = held.copy();
                    extra.setCount(overflow);
                    player.getInventory().offerOrDrop(extra);
                }
                player.getInventory().markDirty();
                player.currentScreenHandler.sendContentUpdates();
                say(player, "Duplicado: " + original + " item(ns)." + (overflow > 0 ? " Excedente no inventário ou no chão." : ""));
            }));
        ServerPlayNetworking.registerGlobalReceiver(VISION_ACTION, (server, player, handler, buffer, response) -> {
            if (buffer.readableBytes() != 1) return;
            int id = buffer.readUnsignedByte();
            server.execute(() -> {
                VisionAction action = VisionAction.fromId(id);
                if (action == null) return;
                if (!allowed(player)) { say(player, "Apenas o dono ou um operador pode usar o Visionário."); return; }
                switch (action) {
                    case DAY -> player.getWorld().setTimeOfDay(1000L);
                    case NIGHT -> player.getWorld().setTimeOfDay(13000L);
                    case RAIN -> player.getWorld().setWeather(0, 6000, true, false);
                    case CLEAR -> player.getWorld().setWeather(6000, 0, false, false);
                    case HEAL -> player.setHealth(player.getMaxHealth());
                    case CLONE -> { VisionSpawns.clonePlayer(player); return; }
                    case FEED -> { player.getHungerManager().setFoodLevel(20); player.getHungerManager().setSaturationLevel(5.0F); }
                    case CLEANSE -> {
                        for (var instance : java.util.List.copyOf(player.getStatusEffects())) {
                            if (!instance.getEffectType().isBeneficial()) player.removeStatusEffect(instance.getEffectType());
                        }
                        player.extinguish();
                    }
                    case NIGHT_VISION -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1200));
                    case WATER_BREATH -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 1200));
                    case FIRE_GUARD -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 1200));
                    case SOFT_LANDING -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 600));
                    case THUNDER -> player.getWorld().setWeather(0, 6000, true, true);
                    case DAWN -> player.getWorld().setTimeOfDay(0L);
                    case SUNSET -> player.getWorld().setTimeOfDay(12000L);
                    case AIR -> player.setAir(player.getMaxAir());
                    case EXTINGUISH -> player.extinguish();
                    case SPEED -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 600, 1));
                    case STRENGTH -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 600, 1));
                    case REGENERATION -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 0));
                    case RESISTANCE -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 600, 0));
                    case HASTE -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 600, 1));
                    case JUMP -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 600, 1));
                    case INVISIBLE -> player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 600, 0));
                    case REPAIR -> {
                        ItemStack stack = player.getMainHandStack();
                        if (!stack.isDamageable() || !stack.isDamaged()) {
                            say(player, "Segure um item danificado para consertá-lo."); return;
                        }
                        stack.setDamage(0);
                        player.getInventory().markDirty();
                        player.currentScreenHandler.sendContentUpdates();
                    }
                }
                say(player, "Visionário realizou: " + action.word);
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(VISIONARY, (server, player, handler, buffer, response) -> {
            Identifier id = buffer.readIdentifier();
            server.execute(() -> {
                if (!allowed(player)) { say(player, "Apenas o dono ou um operador pode usar o Visionário."); return; }
                if (!"minecraft".equals(id.getNamespace()) || !Registry.ITEM.containsId(id)) { say(player, "Item inválido."); return; }
                Item item = Registry.ITEM.get(id);
                if (item == Items.AIR) { say(player, "Esse item não pode ser criado."); return; }
                player.getInventory().offerOrDrop(new ItemStack(item, 1));
                player.currentScreenHandler.sendContentUpdates();
                say(player, "Visionário criou: " + item.getName().getString());
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(GIVE_BLOCK, (server, player, handler, buffer, response) -> {
            Identifier id = buffer.readIdentifier();
            server.execute(() -> {
                if (!allowed(player)) { say(player, "Apenas o dono do mundo ou um operador pode pedir blocos."); return; }
                if (!"minecraft".equals(id.getNamespace()) || !Registry.BLOCK.containsId(id)) { say(player, "Bloco inválido."); return; }
                Block block = Registry.BLOCK.get(id);
                Item item = block.asItem();
                if (item == Items.AIR) { say(player, "Esse bloco não possui item no inventário."); return; }
                player.getInventory().offerOrDrop(new ItemStack(item, 1));
                player.currentScreenHandler.sendContentUpdates();
                say(player, "Entregue: " + item.getName().getString());
            });
        });
    }
}
