package br.com.motoclient;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

final class CloneOrdersScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget target;
    private String status = "A missão começa na sua posição atual.";

    CloneOrdersScreen(Screen parent) {
        super(new LiteralText("Ordens para clones"));
        this.parent = parent;
    }

    @Override protected void init() {
        int x = width / 2 - 99;
        String previous = target == null ? "" : target.getText();
        target = new TextFieldWidget(textRenderer, x, 24, 198, 20, new LiteralText("Alvo opcional"));
        target.setMaxLength(80);
        target.setText(previous);
        addDrawableChild(target);

        add(x, 50, "Coletar", CloneOrder.COLLECT);
        add(x + 102, 50, "Minerar", CloneOrder.MINE);
        add(x, 74, "Caçar", CloneOrder.HUNT);
        add(x + 102, 74, "Proteger (30s)", CloneOrder.GUARD);
        add(x, 98, "Seguir", CloneOrder.FOLLOW);
        add(x + 102, 98, "Esperar", CloneOrder.WAIT);
        add(x, 122, "Chamar todos", CloneOrder.RETURN);
        add(x + 102, 122, "Dispensar todos", CloneOrder.DISMISS);
        add(x, 146, "Varrer itens", CloneOrder.SWEEP);
        addDrawableChild(new ButtonWidget(x + 102, 146, 96, 20, new LiteralText("Voltar"), button -> close()));
    }

    private void add(int x, int y, String label, CloneOrder order) {
        addDrawableChild(new ButtonWidget(x, y, 96, 20, new LiteralText(label), button -> {
            String input = order.acceptsTarget ? target.getText() : "";
            status = send(order, input);
            if (status.equals("Ordem enviada.")) client.setScreen(null);
        }));
    }

    static String send(CloneOrder order, String input) {
        String name = ImaginationText.normalize(input);
        Identifier id = null;
        if (!name.isEmpty()) {
            for (String variant : VisionRequest.variants(name)) {
                id = resolveTarget(order, variant);
                if (id != null) break;
            }
            if (id == null) return "Alvo desconhecido. Use o nome ou o ID.";
        }
        if (!MotoClient.connected(CloneOrders.CHANNEL)) return "Atualize o mod do servidor.";
        var packet = PacketByteBufs.create();
        packet.writeByte(order.id);
        packet.writeString(id == null ? "" : id.toString(), 80);
        ClientPlayNetworking.send(CloneOrders.CHANNEL, packet);
        return "Ordem enviada.";
    }

    private static Identifier resolveTarget(CloneOrder order, String name) {
        String alias = switch (order) {
            case HUNT -> VisionAliases.mob(name);
            case COLLECT, SWEEP -> VisionAliases.item(name);
            case MINE -> switch (name) {
                case "terra" -> "minecraft:dirt";
                case "areia" -> "minecraft:sand";
                case "cascalho" -> "minecraft:gravel";
                case "carvao" -> "minecraft:coal_ore";
                case "ferro" -> "minecraft:iron_ore";
                case "diamante" -> "minecraft:diamond_ore";
                default -> VisionAliases.item(name);
            };
            default -> null;
        };
        Identifier id = name.isEmpty() ? null : Identifier.tryParse(alias == null ? name.replace(' ', '_') : alias);
        if (id == null || id.toString().length() > 80) return null;
        return switch (order) {
            case MINE -> Registry.BLOCK.containsId(id);
            case COLLECT, SWEEP -> Registry.ITEM.containsId(id);
            case HUNT -> Registry.ENTITY_TYPE.containsId(id);
            default -> false;
        } ? id : null;
    }

    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
    @Override public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, 8, 0x55ffff);
        super.render(matrices, mouseX, mouseY, delta);
        if (target.getText().isEmpty() && !target.isFocused()) {
            textRenderer.drawWithShadow(matrices, "Alvo opcional (pedra, zumbi...)", width / 2 - 95, 30, 0xaaaaaa);
        }
        drawCenteredText(matrices, textRenderer, new LiteralText(status), width / 2, 172, 0xdddddd);
    }
}
