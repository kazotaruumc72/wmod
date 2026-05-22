package fr.kazotaruu.wmod.item;

import fr.kazotaruu.wmod.config.MaterialConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;

/**
 * Construit un ToolMaterial à partir d'une config JSON.
 * Les valeurs viennent de data/wmod/materials/*.json -> "tool" : { ... }.
 */
public class ModToolMaterial {

    public static ToolMaterial fromConfig(MaterialConfig.Tool cfg) {
        if (cfg == null) {
            // Fallback : valeurs iron
            return new ToolMaterial(
                    BlockTags.INCORRECT_FOR_IRON_TOOL,
                    250, 6.0F, 2.0F, 14,
                    TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("wmod", "repairs_wmod_tools"))
            );
        }
        TagKey<Block> incorrect = TagKey.create(Registries.BLOCK,
                parseId(cfg.incorrect_for_drops_tag, "minecraft:incorrect_for_iron_tool"));
        TagKey<Item> repairs = TagKey.create(Registries.ITEM,
                parseId(cfg.repair_items_tag, "wmod:repairs_wmod_tools"));

        return new ToolMaterial(
                incorrect,
                cfg.durability,
                cfg.mining_speed,
                cfg.attack_damage_bonus,
                cfg.enchantability,
                repairs
        );
    }

    private static Identifier parseId(String s, String fallback) {
        Identifier id = (s == null) ? null : Identifier.tryParse(s);
        return id != null ? id : Identifier.tryParse(fallback);
    }
}