package br.com.motoclient;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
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

public final class VisionaryScreen extends Screen {
    private static final int COLS = 8, STEP = 24;
    private record Entry(Item item, ItemStack stack, String id, String name) { }
    private final List<Entry> blocks = new ArrayList<>();
    private final List<Entry> filtered = new ArrayList<>();
    private TextFieldWidget search;
    private int page, left, top, rows, pageSize;
    private String status = "Ex.: quero 16 tochas ou invoque 2 lobos";
    public VisionaryScreen() {
        super(new LiteralText("Visionário - faça um pedido"));
        for (Item b : Registry.ITEM) {
            Identifier id = Registry.ITEM.getId(b);
            if (id != null && "minecraft".equals(id.getNamespace()) && b != Items.AIR) {
                ItemStack stack = new ItemStack(b);
                blocks.add(new Entry(b, stack, ImaginationText.normalize(id.toString()),
                        ImaginationText.normalize(stack.getName().getString())));
            }
        }
        blocks.sort(Comparator.comparing(Entry::id));
        filtered.addAll(blocks);
    }
    @Override protected void init() {
        rows = Math.max(1, Math.min(4, (height - 148) / STEP));
        pageSize = COLS * rows;
        left = width / 2 - COLS * STEP / 2; top = 48;
        String previousQuery = search == null ? "" : search.getText();
        int previousPage = page;
        search = new TextFieldWidget(textRenderer, left, top - 25, COLS * STEP, 20, new LiteralText("Buscar"));
        search.setMaxLength(128);
        search.setChangedListener(this::filter);
        search.setText(previousQuery);
        page = Math.min(previousPage, Math.max(0, (filtered.size() - 1) / pageSize));
        addDrawableChild(search);
        int bottom = top + rows * STEP + 4;
        addDrawableChild(new ButtonWidget(left, bottom, 36, 20, new LiteralText("<"), b -> { if (page > 0) page--; }));
        addDrawableChild(new ButtonWidget(left + 40, bottom, 36, 20, new LiteralText(">"), b -> { if ((page + 1) * pageSize < filtered.size()) page++; }));
        addDrawableChild(new ButtonWidget(left + 80, bottom, 55, 20, new LiteralText("Realizar"), b -> realize()));
        addDrawableChild(new ButtonWidget(left + 140, bottom, 52, 20, new LiteralText("Voltar"), b -> close()));
        addDrawableChild(new ButtonWidget(left, bottom + 53, 57, 20, new LiteralText("Mobs"), b -> client.setScreen(new VisionMobScreen())));
        addDrawableChild(new ButtonWidget(left + 61, bottom + 53, 70, 20, new LiteralText("Exemplos"), b -> client.setScreen(new VisionExamplesScreen(this))));
        addDrawableChild(new ButtonWidget(left + 135, bottom + 53, 57, 20, new LiteralText("Ordens"), b -> client.setScreen(new CloneOrdersScreen(this))));
    }
    private void sendAction(VisionAction action) {
        if (MotoClient.connected(MotoMod.VISION_ACTION)) {
            PacketByteBuf buf = PacketByteBufs.create(); buf.writeVarInt(action.id);
            ClientPlayNetworking.send(MotoMod.VISION_ACTION, buf); status = "Pedido enviado: " + action.word;
        } else status = "O servidor não oferece o Visionário.";
    }
    private void sendItem(Item item) {
        if (MotoClient.connected(MotoMod.VISIONARY)) {
            PacketByteBuf buf = PacketByteBufs.create(); buf.writeIdentifier(Registry.ITEM.getId(item));
            ClientPlayNetworking.send(MotoMod.VISIONARY, buf); status = "Item solicitado";
        } else status = "O servidor não oferece o Visionário.";
    }
    private void realize() {
        CloneOrder.Request order = CloneOrder.parse(search.getText());
        if (order != null) {
            status = CloneOrdersScreen.send(order.order(), order.target());
            if (status.equals("Ordem enviada.")) client.setScreen(null);
            return;
        }
        VisionRequest request = VisionRequest.parse(search.getText());
        if (request.kind() == VisionRequest.Kind.AUTO && request.count() == 1) {
            VisionAction action = VisionAction.fromText(request.name());
            if (action != null) { sendAction(action); return; }
        }
        if (request.kind() == VisionRequest.Kind.CLONE) {
            if (request.count() == 1) sendAction(VisionAction.CLONE);
            else sendDelivery(VisionDelivery.CLONE, null, request.count());
            return;
        }
        if (request.name().isEmpty()) { status = "Escreva um pedido. Ex.: me dê 16 tochas."; return; }
        for (String name : VisionRequest.variants(request.name())) {
            List<Entry> matches = request.kind() == VisionRequest.Kind.MOB ? List.of() : exactItems(name);
            EntityType<?> mob = request.kind() == VisionRequest.Kind.ITEM ? null : exactMob(name);
            if (matches.size() > 1 || (!matches.isEmpty() && mob != null)) {
                status = "Nome ambíguo: use item, mob ou o ID exato.";
                return;
            }
            if (mob != null) {
                if (request.count() == 1 && MotoClient.connected(MotoMod.SUMMON_MOB)) {
                    VisionMobScreen.send(mob); status = "Mob solicitado";
                } else sendDelivery(VisionDelivery.MOB, Registry.ENTITY_TYPE.getId(mob), request.count());
                return;
            }
            if (!matches.isEmpty()) {
                Item item = matches.get(0).item();
                if (request.count() == 1) sendItem(item);
                else sendDelivery(VisionDelivery.ITEM, Registry.ITEM.getId(item), request.count());
                return;
            }
        }
        status = filtered.isEmpty() ? "Não entendi. Use Exemplos, Mobs ou um ID."
                : "Sem resultado exato. Confira os itens abaixo.";
    }

    private List<Entry> exactItems(String name) {
        String alias = VisionAliases.item(name);
        String id = name.replace(' ', '_');
        for (Entry entry : blocks) {
            if (entry.id().equals(alias) || entry.id().equals(id) || entry.id().equals("minecraft:" + id)) {
                return List.of(entry);
            }
        }
        return blocks.stream().filter(entry -> entry.name().equals(name)).toList();
    }

    private static EntityType<?> exactMob(String name) {
        String alias = VisionAliases.mob(name);
        var mob = VisionMobScreen.findExact(alias == null ? name : alias);
        return mob == null ? VisionMobScreen.findExact(name.replace(' ', '_')) : mob;
    }

    private void sendDelivery(int kind, Identifier id, int count) {
        int limit = kind == VisionDelivery.ITEM ? VisionRequest.ITEM_LIMIT : VisionRequest.ENTITY_LIMIT;
        if (!VisionRequest.validCount(count, limit)) { status = "A quantidade deve ser de 1 a " + limit + "."; return; }
        if (!MotoClient.connected(VisionDelivery.CHANNEL)) {
            status = "O servidor precisa do Visionário 1.8 para quantidades.";
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(kind).writeByte(count);
        buf.writeString(id == null ? "" : id.toString(), VisionDelivery.ID_LENGTH);
        ClientPlayNetworking.send(VisionDelivery.CHANNEL, buf);
        status = "Pedido enviado: " + count + " unidades";
    }

    private void filter(String query) {
        VisionRequest request = VisionRequest.parse(query);
        var names = VisionRequest.variants(request.name());
        filtered.clear();
        if (request.kind() != VisionRequest.Kind.MOB && request.kind() != VisionRequest.Kind.CLONE) {
            for (Entry entry : blocks) {
                for (String name : names) {
                    if (entry.id().contains(name.replace(' ', '_')) || entry.name().contains(name)
                            || entry.id().equals(VisionAliases.item(name))) {
                        filtered.add(entry); break;
                    }
                }
            }
        }
        page = 0;
        status = "Ex.: quero 16 tochas ou invoque 2 lobos";
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (search.isFocused() && (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER
                || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER)) {
            realize();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && x >= left && y >= top && x < left + COLS * STEP && y < top + rows * STEP) {
            int col = (int)(x - left) / STEP, row = (int)(y - top) / STEP;
            int index = page * pageSize + row * COLS + col;
            if (index < filtered.size()) {
                var item = filtered.get(index).item();
                int count = VisionRequest.parse(search.getText()).count();
                if (count == 1) sendItem(item);
                else sendDelivery(VisionDelivery.ITEM, Registry.ITEM.getId(item), count);
            }
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
    void example(String phrase) {
        search.setText(phrase);
        setFocused(search);
        search.setTextFieldFocused(true);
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
        drawCenteredText(matrices, textRenderer, new LiteralText(textRenderer.trimToWidth(status, width - 8)), width / 2, top + rows * STEP + 40, 0xdddddd);
        if (hover != null) renderTooltip(matrices, hover, mouseX, mouseY);
    }
}
