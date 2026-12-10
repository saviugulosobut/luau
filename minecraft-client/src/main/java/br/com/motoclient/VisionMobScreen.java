package br.com.motoclient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public final class VisionMobScreen extends Screen {
    private static final int COLS = 8, STEP = 24;
    private record Entry(EntityType<?> type, ItemStack icon, String id, String name) { }
    private final List<Entry> entries = new ArrayList<>(), filtered = new ArrayList<>();
    private TextFieldWidget search;
    private int page, left, top, rows, pageSize;

    public VisionMobScreen() {
        super(new LiteralText("Visionário - mobs"));
        for (EntityType<?> type : Registry.ENTITY_TYPE) {
            Identifier id = Registry.ENTITY_TYPE.getId(type);
            Item icon = VisionMobSupport.icon(type);
            if (id != null && "minecraft".equals(id.getNamespace()) && icon != null) {
                entries.add(new Entry(type, new ItemStack(icon), ImaginationText.normalize(id.toString()),
                        ImaginationText.normalize(type.getName().getString())));
            }
        }
        entries.sort(Comparator.comparing(Entry::id));
        filtered.addAll(entries);
    }
    @Override protected void init() {
        rows = Math.max(1, Math.min(4, (height - 90) / STEP));
        pageSize = COLS * rows; left = width / 2 - COLS * STEP / 2; top = 48;
        String previousQuery = search == null ? "" : search.getText(); int previousPage = page;
        search = new TextFieldWidget(textRenderer, left, top - 25, COLS * STEP, 20, new LiteralText("Buscar mob"));
        search.setMaxLength(80); search.setChangedListener(this::filter); search.setText(previousQuery);
        page = Math.min(previousPage, Math.max(0, (filtered.size() - 1) / pageSize)); addDrawableChild(search);
        int bottom = top + rows * STEP + 4;
        addDrawableChild(new ButtonWidget(left, bottom, 58, 20, new LiteralText("<"), b -> { if (page > 0) page--; }));
        addDrawableChild(new ButtonWidget(left + 67, bottom, 58, 20, new LiteralText(">"), b -> { if ((page + 1) * pageSize < filtered.size()) page++; }));
        addDrawableChild(new ButtonWidget(left + 134, bottom, 58, 20, new LiteralText("Voltar"), b -> close()));
    }
    private void filter(String query) {
        String q = ImaginationText.normalize(query); String alias = VisionAliases.mob(q); filtered.clear();
        for (Entry entry : entries) if (entry.id().contains(q) || entry.name().contains(q) || entry.id().equals(alias)) filtered.add(entry);
        page = 0;
    }
    static EntityType<?> findExact(String q) {
        EntityType<?> result = null;
        for (EntityType<?> type : Registry.ENTITY_TYPE) {
            Identifier id = Registry.ENTITY_TYPE.getId(type);
            if (id == null || !"minecraft".equals(id.getNamespace()) || VisionMobSupport.icon(type) == null) continue;
            if (id.toString().equals(q) || id.getPath().equals(q) || ImaginationText.normalize(type.getName().getString()).equals(q)) {
                if (result != null && result != type) return null;
                result = type;
            }
        }
        return result;
    }
    static void send(EntityType<?> type) {
        if (!MotoClient.connected(MotoMod.SUMMON_MOB)) return;
        PacketByteBuf buf = PacketByteBufs.create(); buf.writeIdentifier(Registry.ENTITY_TYPE.getId(type));
        ClientPlayNetworking.send(MotoMod.SUMMON_MOB, buf);
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && x >= left && y >= top && x < left + COLS * STEP && y < top + rows * STEP) {
            int index = page * pageSize + ((int)(y - top) / STEP) * COLS + (int)(x - left) / STEP;
            if (index < filtered.size()) send(filtered.get(index).type());
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
    @Override public void close() { client.setScreen(new VisionaryScreen()); }
    @Override public boolean shouldPause() { return false; }
    @Override public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices); drawCenteredText(matrices, textRenderer, title, width / 2, 6, 0x55ffff);
        super.render(matrices, mouseX, mouseY, delta);
        EntityType<?> hover = null;
        for (int i = 0; i < pageSize && page * pageSize + i < filtered.size(); i++) {
            int x = left + (i % COLS) * STEP, y = top + (i / COLS) * STEP;
            fill(matrices, x, y, x + 22, y + 22, 0x88333333);
            Entry entry = filtered.get(page * pageSize + i);
            client.getItemRenderer().renderInGuiWithOverrides(entry.icon(), x + 3, y + 3);
            if (mouseX >= x && mouseX < x + 22 && mouseY >= y && mouseY < y + 22) hover = entry.type();
        }
        int pages = Math.max(1, (filtered.size() + pageSize - 1) / pageSize);
        drawCenteredText(matrices, textRenderer, new LiteralText("Página " + (page + 1) + "/" + pages + " | " + filtered.size() + " mobs"), width / 2, top + rows * STEP + 28, 0xdddddd);
        if (hover != null) renderTooltip(matrices, hover.getName(), mouseX, mouseY);
    }
}
