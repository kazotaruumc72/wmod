package fr.kazotaruu.wmod.config;

import java.util.HashMap;
import java.util.Map;

/**
 * Définition d'un matériau (outils + armure) chargée depuis JSON.
 * Voir data/wmod/materials/*.json.
 */
public class MaterialConfig {
    public Tool  tool;
    public Armor armor;

    public static class Tool {
        public int    durability             = 250;
        public float  mining_speed           = 6.0F;
        public float  attack_damage_bonus    = 2.0F;
        public int    enchantability         = 14;
        /** Tag des blocs que l'outil ne peut PAS miner. Ex: "minecraft:incorrect_for_iron_tool". */
        public String incorrect_for_drops_tag = "minecraft:incorrect_for_iron_tool";
        /** Tag des items pouvant réparer l'outil. */
        public String repair_items_tag        = "wmod:repairs_wmod_tools";
    }

    public static class Armor {
        public int    durability_multiplier  = 15;
        /** Défense par pièce : helmet, chestplate, leggings, boots, body. */
        public Map<String, Integer> defense  = new HashMap<>();
        public int    enchantability         = 9;
        public String equip_sound            = "minecraft:item.armor.equip_iron";
        public float  toughness              = 0.0F;
        public float  knockback_resistance   = 0.0F;
        public String repair_items_tag       = "wmod:repairs_wmod_tools";
        /** Identifiant de l'asset visuel (cf. assets/wmod/equipment/<name>.json). */
        public String asset_id               = "wmod:wmod";
    }
}