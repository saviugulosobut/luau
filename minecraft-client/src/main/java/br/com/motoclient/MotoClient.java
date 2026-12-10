package br.com.motoclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.util.Properties;

public final class MotoClient implements ClientModInitializer {
    static boolean fps = true, coords = true, durability = true;
    private static AstroPower selectedPower;
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("motoclient.properties");
    static void save() {
        Properties p = new Properties();
        p.setProperty("fps", Boolean.toString(fps)); p.setProperty("coords", Boolean.toString(coords)); p.setProperty("durability", Boolean.toString(durability));
        try { Files.createDirectories(CONFIG.getParent()); try (OutputStream out = Files.newOutputStream(CONFIG)) { p.store(out, "Moto Client HUD"); } }
        catch (IOException e) { System.err.println("Moto Client: não foi possível salvar: " + e); }
    }
    static void load() {
        Properties p = new Properties();
        if (!Files.exists(CONFIG)) return;
        try (InputStream in = Files.newInputStream(CONFIG)) {
            p.load(in); fps = Boolean.parseBoolean(p.getProperty("fps", "true")); coords = Boolean.parseBoolean(p.getProperty("coords", "true")); durability = Boolean.parseBoolean(p.getProperty("durability", "true"));
        } catch (IOException e) { System.err.println("Moto Client: não foi possível ler: " + e); }
    }
    static boolean connected(Identifier channel) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.getNetworkHandler() == null) return false;
        if (!ClientPlayNetworking.canSend(channel)) {
            c.player.sendMessage(new LiteralText("§b[Moto] §fO servidor precisa ter o Moto Client instalado."), false);
            return false;
        }
        return true;
    }
    static void usePower(AstroPower power) {
        selectedPower = power;
        if (connected(MotoMod.ASTRO_POWER)) {
            var packet = PacketByteBufs.create();
            packet.writeVarInt(power.id);
            ClientPlayNetworking.send(MotoMod.ASTRO_POWER, packet);
        }
    }
    @Override public void onInitializeClient() {
        load();
        EntityRendererRegistry.register(MotoMod.CLONE_TYPE, VisionCloneRenderer::new);
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.motoclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.category.motoclient"));
        KeyBinding dupe = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.motoclient.duplicate", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.category.motoclient"));
        KeyBinding powers = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.motoclient.powers", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.category.motoclient"));
        KeyBinding repeatPower = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.motoclient.repeat_power", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "key.category.motoclient"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) { if (client.player != null && client.currentScreen == null) client.setScreen(new MotoScreen()); }
            while (powers.wasPressed()) { if (client.player != null && client.currentScreen == null) client.setScreen(new AstroScreen()); }
            while (repeatPower.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    if (selectedPower == null) client.player.sendMessage(new LiteralText("§b[Moto] §fEscolha um poder no menu primeiro."), false);
                    else usePower(selectedPower);
                }
            }
            while (dupe.wasPressed()) { if (client.currentScreen == null && connected(MotoMod.DUPLICATE)) ClientPlayNetworking.send(MotoMod.DUPLICATE, PacketByteBufs.empty()); }
        });
        HudRenderCallback.EVENT.register((MatrixStack matrices, float tickDelta) -> {
            MinecraftClient c = MinecraftClient.getInstance();
            if (c.player == null || c.options.hudHidden) return;
            int y = 5;
            if (fps) { c.textRenderer.drawWithShadow(matrices, "§bMoto §f" + c.fpsDebugString.split(" ", 2)[0] + " FPS", 5, y, 0xffffff); y += 11; }
            if (coords) { c.textRenderer.drawWithShadow(matrices, String.format("XYZ: %d / %d / %d", c.player.getBlockX(), c.player.getBlockY(), c.player.getBlockZ()), 5, y, 0xffffff); y += 11; }
            if (durability && c.player.getMainHandStack().isDamageable()) {
                var s = c.player.getMainHandStack();
                c.textRenderer.drawWithShadow(matrices, "Durabilidade: " + (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage(), 5, y, 0xffffff);
            }
        });
    }
}
