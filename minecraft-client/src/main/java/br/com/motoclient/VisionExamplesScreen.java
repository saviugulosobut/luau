package br.com.motoclient;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

final class VisionExamplesScreen extends Screen {
    private static final String[] EXAMPLES = {
            "me de vinte e duas tochas", "vc pode invocar dois lobos", "crie 3 copias de mim",
            "agora eh dia", "quero correr mais rapido", "quero ficar invisivel",
            "que chova", "clone me proteja", "varrer diamantes"
    };
    private final VisionaryScreen parent;

    VisionExamplesScreen(VisionaryScreen parent) {
        super(new LiteralText("Exemplos — toque para preencher"));
        this.parent = parent;
    }

    @Override protected void init() {
        for (int i = 0; i < EXAMPLES.length; i++) {
            String phrase = EXAMPLES[i];
            addDrawableChild(new ButtonWidget(width / 2 - 102 + (i % 2) * 104, 22 + (i / 2) * 22,
                    100, 20, new LiteralText(textRenderer.trimToWidth(phrase, 94)), b -> {
                        client.setScreen(parent);
                        parent.example(phrase);
                    }));
        }
        addDrawableChild(new ButtonWidget(width / 2 - 50, 134, 100, 20, new LiteralText("Voltar"), b -> close()));
    }
    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
    @Override public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, 6, 0x55ffff);
        super.render(matrices, mouseX, mouseY, delta);
    }
}
