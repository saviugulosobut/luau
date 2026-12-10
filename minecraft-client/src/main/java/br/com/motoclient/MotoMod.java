package br.com.motoclient;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
        AstroPowers.register();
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
            int id = buffer.readVarInt();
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
