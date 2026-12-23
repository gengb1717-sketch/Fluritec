package ru.arcana.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import ru.arcana.ArcanaMod;

public final class ArcanaItems {
    public static final Item ARCANE_GRIMOIRE = Registry.register(
            Registries.ITEM,
            ArcanaMod.id("arcane_grimoire"),
            new ArcaneGrimoireItem(new Item.Settings().maxCount(1))
    );

    private ArcanaItems() {}

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(ARCANE_GRIMOIRE));
    }
}
