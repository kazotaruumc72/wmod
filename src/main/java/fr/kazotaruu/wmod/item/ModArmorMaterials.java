package fr.kazotaruu.wmod.item;

import fr.kazotaruu.wmod.config.MaterialConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;
import java.util.Locale;

/**
 * Construit un ArmorMaterial à partir d'une config JSON.
 * Les valeurs viennent de data/wmod/materials/*.json -> "armor" : { ... }.
 */
public class ModArmorMaterials {

    public static ArmorMaterial fromConfig(MaterialConfig.Armor cfg) {
        if (cfg == null) {
            throw new IllegalStateException("Le matériau utilisé pour une armure n'a pas de section 'armor'.");
        }

        EnumMap<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
        cfg.defense.forEach((key, val) -> {
            try {
                defense.put(ArmorType.valueOf(key.toUpperCase(Locale.ROOT)), val);
            } catch (IllegalArgumentException ignored) {
                // clé inconnue dans le JSON, on l'ignore
            }
        });

        Holder<SoundEvent> sound = lookupSound(cfg.equip_sound);

        TagKey<Item> repairs = TagKey.create(Registries.ITEM,
                parseId(cfg.repair_items_tag, "wmod:repairs_wmod_tools"));

        @SuppressWarnings({"unchecked", "rawtypes"})
        ResourceKey<EquipmentAsset> assetKey = ResourceKey.create(
                (ResourceKey) EquipmentAssets.ROOT_ID,
                parseId(cfg.asset_id, "wmod:wmod")
        );

        return new ArmorMaterial(
                cfg.durability_multiplier,
                defense,
                cfg.enchantability,
                sound,
                cfg.toughness,
                cfg.knockback_resistance,
                repairs,
                assetKey
        );
    }

    private static Holder<SoundEvent> lookupSound(String idStr) {
        if (idStr == null) return SoundEvents.ARMOR_EQUIP_IRON;
        Identifier id = Identifier.tryParse(idStr);
        if (id == null) return SoundEvents.ARMOR_EQUIP_IRON;
        SoundEvent ev = BuiltInRegistries.SOUND_EVENT.getValue(id);
        if (ev == null) return SoundEvents.ARMOR_EQUIP_IRON;
        return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ev);
    }

    private static Identifier parseId(String s, String fallback) {
        Identifier id = (s == null) ? null : Identifier.tryParse(s);
        return id != null ? id : Identifier.tryParse(fallback);
    }
}