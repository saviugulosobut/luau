package br.com.motoclient;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public final class AstroScreen extends Screen {
    private static final int PER_PAGE = 5;
    private String detail = "Toque em um poder para ativá-lo.";
    private int top, page;
    public AstroScreen() { super(new LiteralText("Poderes")); }
    @Override protected void init() {
        top = Math.max(25, (height - 172) / 2);
        int x = width / 2 - 100, y = top;
        AstroPower[] powers = AstroPower.values();
        for (int i = page * PER_PAGE; i < Math.min(powers.length, (page + 1) * PER_PAGE); i++) {
            AstroPower power = powers[i];
            addDrawableChild(new ButtonWidget(x, y, 200, 20,
                    new LiteralText(power.name + "  |  " + power.cooldownSeconds + "s"), b -> {
                detail = power.description;
                MotoClient.usePower(power);
            }));
            y += 22;
        }
        int navigationY = top + 128;
        addDrawableChild(new ButtonWidget(x, navigationY, 60, 20, new LiteralText("<"), b -> {
            if (page > 0) { page--; clearChildren(); init(); }
        }));
        addDrawableChild(new ButtonWidget(x + 70, navigationY, 60, 20, new LiteralText(">"), b -> {
            if ((page + 1) * PER_PAGE < powers.length) { page++; clearChildren(); init(); }
        }));
        addDrawableChild(new ButtonWidget(x + 140, navigationY, 60, 20, new LiteralText("Voltar"), b -> close()));
    }
    @Override public void close() { client.setScreen(new MotoScreen()); }
    @Override public boolean shouldPause() { return false; }
    @Override public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        int pages = (AstroPower.values().length + PER_PAGE - 1) / PER_PAGE;
        drawCenteredText(matrices, textRenderer, new LiteralText("Poderes " + (page + 1) + "/" + pages), width / 2, 6, 0x55ffff);
        super.render(matrices, mouseX, mouseY, delta);
        drawCenteredText(matrices, textRenderer, new LiteralText(detail), width / 2, top + 112, 0xdddddd);
    }
}
