package br.com.motoclient;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class VisionaryScreen extends Screen {
    private static final int COLS = 8, STEP = 24;
    private record Entry(Item item, ItemStack stack, String id, String name) { }
    private final List<Entry> blocks = new ArrayList<>();
    private final List<Entry> filtered = new ArrayList<>();
    private TextFieldWidget search;
    private int page, left, top, rows, pageSize;
    private String status = "Ideias: dia, noite, chuva, sol, curar";
    public VisionaryScreen() {
        super(new LiteralText("Visionário - itens"));
        for (Item b : Registry.ITEM) {
            Identifier id = Registry.ITEM.getId(b);
            if (id != null && "minecraft".equals(id.getNamespace()) && b != Items.AIR) {
                ItemStack stack = new ItemStack(b);
                blocks.add(new Entry(b, stack, id.toString().toLowerCase(Locale.ROOT),
                        stack.getName().getString().toLowerCase(Locale.ROOT)));
            }
        }
        blocks.sort(Comparator.comparing(Entry::id));
        filtered.addAll(blocks);
    }
    @Override protected void init() {
        rows = Math.max(1, Math.min(4, (height - 90) / STEP));
        pageSize = COLS * rows;
        left = width / 2 - COLS * STEP / 2; top = 48;
        String previousQuery = search == null ? "" : search.getText();
        int previousPage = page;
        search = new TextFieldWidget(textRenderer, left, top - 25, COLS * STEP, 20, new LiteralText("Buscar"));
        search.setMaxLength(80);
        search.setChangedListener(this::filter);
        search.setText(previousQuery);
        page = Math.min(previousPage, Math.max(0, (filtered.size() - 1) / pageSize));
        addDrawableChild(search);
        int bottom = top + rows * STEP + 4;
        addDrawableChild(new ButtonWidget(left, bottom, 36, 20, new LiteralText("<"), b -> { if (page > 0) page--; }));
        addDrawableChild(new ButtonWidget(left + 40, bottom, 36, 20, new LiteralText(">"), b -> { if ((page + 1) * pageSize < filtered.size()) page++; }));
        addDrawableChild(new ButtonWidget(left + 80, bottom, 55, 20, new LiteralText("Realizar"), b -> realize()));
        addDrawableChild(new ButtonWidget(left + 140, bottom, 52, 20, new LiteralText("Voltar"), b -> close()));
    }
    private void realize() {
        VisionAction action = VisionAction.fromText(search.getText());
        if (action == null) { status = "Use: dia, noite, chuva, sol ou curar"; return; }
        if (MotoClient.connected(MotoMod.VISION_ACTION)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(action.id);
            ClientPlayNetworking.send(MotoMod.VISION_ACTION, buf);
            status = "Pedido enviado: " + action.word;
        }
    }
    private void filter(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim(); filtered.clear();
        for (Entry entry : blocks) {
            if (entry.id().contains(q) || entry.name().contains(q)) filtered.add(entry);
        }
        page = 0;
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && x >= left && y >= top && x < left + COLS * STEP && y < top + rows * STEP) {
            int col = (int)(x - left) / STEP, row = (int)(y - top) / STEP;
            int index = page * pageSize + row * COLS + col;
            if (index < filtered.size() && MotoClient.connected(MotoMod.VISIONARY)) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeIdentifier(Registry.ITEM.getId(filtered.get(index).item()));
                ClientPlayNetworking.send(MotoMod.VISIONARY, buf);
            }
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
    @Override public void close() { client.setScreen(new MotoScreen()); }
    @Override public boolean shouldPause() { return false; }
    @Override public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, 6, 0x55ffff);
        super.render(matrices, mouseX, mouseY, delta);
        ItemStack hover = null;
        for (int i = 0; i < pageSize && page * pageSize + i < filtered.size(); i++) {
            int x = left + (i % COLS) * STEP, y = top + (i / COLS) * STEP;
            fill(matrices, x, y, x + 22, y + 22, 0x88333333);
            ItemStack stack = filtered.get(page * pageSize + i).stack();
            client.getItemRenderer().renderInGuiWithOverrides(stack, x + 3, y + 3);
            if (mouseX >= x && mouseX < x + 22 && mouseY >= y && mouseY < y + 22) hover = stack;
        }
        int pages = Math.max(1, (filtered.size() + pageSize - 1) / pageSize);
        drawCenteredText(matrices, textRenderer, new LiteralText("Página " + (page + 1) + "/" + pages + "  |  " + filtered.size() + " itens"), width / 2, top + rows * STEP + 28, 0xdddddd);
        drawCenteredText(matrices, textRenderer, new LiteralText(status), width / 2, top + rows * STEP + 40, 0xdddddd);
        if (hover != null) renderTooltip(matrices, hover, mouseX, mouseY);
    }
}
