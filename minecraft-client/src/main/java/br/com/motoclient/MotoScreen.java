package br.com.motoclient;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public final class MotoScreen extends Screen {
    public MotoScreen() { super(new LiteralText("Moto Client")); }
    private ButtonWidget button(int x, int y, String text, ButtonWidget.PressAction action) {
        return addDrawableChild(new ButtonWidget(x, y, 146, 20, new LiteralText(text), action));
    }
    @Override protected void init() {
        int x = width / 2 - 150, y = Math.max(30, height / 2 - 80);
        button(x, y, "Blocos (busca)", b -> client.setScreen(new BlockScreen()));
        button(x + 154, y, "Duplicar item [Z]", b -> { if (MotoClient.connected(MotoMod.DUPLICATE)) net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(MotoMod.DUPLICATE, net.fabricmc.fabric.api.networking.v1.PacketByteBufs.empty()); });
        button(x, y + 24, "FPS: econômico", b -> preset(4));
        button(x + 154, y + 24, "FPS: equilibrado", b -> preset(6));
        button(x, y + 48, "FPS HUD: " + state(MotoClient.fps), b -> { MotoClient.fps = !MotoClient.fps; b.setMessage(new LiteralText("FPS HUD: " + state(MotoClient.fps))); MotoClient.save(); });
        button(x + 154, y + 48, "Coordenadas: " + state(MotoClient.coords), b -> { MotoClient.coords = !MotoClient.coords; b.setMessage(new LiteralText("Coordenadas: " + state(MotoClient.coords))); MotoClient.save(); });
        button(x, y + 72, "Durabilidade: " + state(MotoClient.durability), b -> { MotoClient.durability = !MotoClient.durability; b.setMessage(new LiteralText("Durabilidade: " + state(MotoClient.durability))); MotoClient.save(); });
        button(x + 154, y + 72, "Configurações do jogo", b -> client.setScreen(new net.minecraft.client.gui.screen.option.OptionsScreen(this, client.options)));
        button(x, y + 96, "Poderes celestes [V]", b -> client.setScreen(new AstroScreen()));
        button(x + 154, y + 96, "Visionário (itens)", b -> client.setScreen(new VisionaryScreen()));
        button(width / 2 - 73, y + 120, "Fechar", b -> close());
    }
    private static String state(boolean b) { return b ? "sim" : "não"; }
    private void preset(int distance) {
        client.options.viewDistance = distance;
        client.options.graphicsMode = GraphicsMode.FAST;
        client.options.cloudRenderMode = CloudRenderMode.OFF;
        client.options.particles = ParticlesMode.MINIMAL;
        client.options.entityShadows = false;
        client.options.write();
        if (client.worldRenderer != null) client.worldRenderer.reload();
        client.player.sendMessage(new LiteralText("§b[Moto] §fPerfil aplicado: " + distance + " chunks, gráficos rápidos, poucas partículas."), false);
    }
    @Override public boolean shouldPause() { return false; }
    @Override public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, 10, 0x55ffff);
        super.render(matrices, mouseX, mouseY, delta);
    }
}
