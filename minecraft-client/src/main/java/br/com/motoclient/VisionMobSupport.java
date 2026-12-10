package br.com.motoclient;

import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;

/** A finite list of safe vanilla mob factories; client and server share this rule. */
final class VisionMobSupport {
    private VisionMobSupport() { }
    static Item icon(EntityType<?> type) {
        SpawnEggItem egg = SpawnEggItem.forEntity(type);
        if (egg != null) return egg;
        if (type == EntityType.IRON_GOLEM) return Items.IRON_BLOCK;
        if (type == EntityType.SNOW_GOLEM) return Items.SNOW_BLOCK;
        return null;
    }
}
