package com.example.darkrelics;

import com.example.darkrelics.item.EmberBladeItem;
import com.example.darkrelics.item.FrostScepterItem;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class ModItems {
    // 1. Огненный клинок
    public static final Item EMBER_BLADE = registerItem("ember_blade",
            new EmberBladeItem(ToolMaterials.NETHERITE, 4, -2.2f,
                    new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC).fireproof()));

    // 2. Ледяной скипетр
    public static final Item FROST_SCEPTER = registerItem("frost_scepter",
            new FrostScepterItem(ToolMaterials.NETHERITE, 2, -2.8f,
                    new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(DarkRelics.MOD_ID, name), item);
    }

    public static void registerModItems() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(EMBER_BLADE);
            entries.add(FROST_SCEPTER);
        });
    }
}
