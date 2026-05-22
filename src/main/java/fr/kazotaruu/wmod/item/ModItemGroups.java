package fr.kazotaruu.wmod.item;

import fr.kazotaruu.wmod.Wmod;
import fr.kazotaruu.wmod.config.ConfigLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Onglet créatif du mod. Affiche tous les items enregistrés via JSON, dans l'ordre de chargement.
 */
public class ModItemGroups {

    public static final ResourceKey<CreativeModeTab> WMOD_GROUP_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(Wmod.MOD_ID, "wmod")
    );

    public static void registerModItemGroups() {
        Item iconItem = pickIcon();
        CreativeModeTab group = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 7)
                .title(Component.translatable("itemgroup.wmod.wmod"))
                .icon(() -> new ItemStack(iconItem))
                .displayItems((params, output) -> {
                    for (Identifier id : ConfigLoader.REGISTERED_ITEMS) {
                        Item item = BuiltInRegistries.ITEM.getValue(id);
                        if (item != null && item != Items.AIR) {
                            output.accept(item);
                        }
                    }
                })
                .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, WMOD_GROUP_KEY, group);
    }

    private static Item pickIcon() {
        // 1er item enregistré ; fallback sur stone si rien
        for (Identifier id : ConfigLoader.REGISTERED_ITEMS) {
            Item item = BuiltInRegistries.ITEM.getValue(id);
            if (item != null && item != Items.AIR) return item;
        }
        return Items.STONE;
    }
}