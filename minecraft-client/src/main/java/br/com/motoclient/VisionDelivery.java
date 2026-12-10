package br.com.motoclient;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

final class VisionDelivery {
    static final Identifier CHANNEL = new Identifier("motoclient", "vision_delivery_v1");
    static final int ITEM = 0, MOB = 1, CLONE = 2;
    static final int ID_LENGTH = 128;

    private VisionDelivery() { }

    static void register() {
        ServerPlayNetworking.registerGlobalReceiver(CHANNEL, (server, player, handler, buffer, response) -> {
            if (buffer.readableBytes() > 4 * ID_LENGTH + 8) return;
            int kind, count;
            Identifier id;
            try {
                kind = buffer.readUnsignedByte();
                count = buffer.readUnsignedByte();
                String name = buffer.readString(ID_LENGTH);
                id = Identifier.tryParse(name);
                if (buffer.isReadable() || kind > CLONE || (kind == CLONE ? !name.isEmpty()
                        : id == null || !"minecraft".equals(id.getNamespace()))) return;
                if (!VisionRequest.validCount(count, kind == ITEM ? VisionRequest.ITEM_LIMIT : VisionRequest.ENTITY_LIMIT)) return;
            } catch (RuntimeException malformed) {
                return;
            }
            server.execute(() -> {
                if (!MotoMod.allowed(player) || !player.isAlive() || player.isSpectator()) {
                    MotoMod.say(player, "Pedido indisponível: requer dono do mundo ou operador em jogo.");
                    return;
                }
                if (kind == ITEM) {
                    if (!Registry.ITEM.containsId(id) || Registry.ITEM.get(id) == Items.AIR) {
                        MotoMod.say(player, "Item inválido."); return;
                    }
                    var item = Registry.ITEM.get(id);
                    for (int left = count; left > 0;) {
                        int size = Math.min(left, item.getMaxCount());
                        player.getInventory().offerOrDrop(new ItemStack(item, size));
                        left -= size;
                    }
                    player.currentScreenHandler.sendContentUpdates();
                    MotoMod.say(player, "Visionário criou " + count + " × " + item.getName().getString());
                } else {
                    int created = 0;
                    while (created < count && (kind == CLONE ? VisionSpawns.clonePlayer(player) : VisionSpawns.mob(player, id))) created++;
                    if (count > 1) MotoMod.say(player, "Invocação: " + created + "/" + count + " concluída.");
                }
            });
        });
    }
}
