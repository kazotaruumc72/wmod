package fr.kazotaruu.wmod.config;

/**
 * Définition d'un item chargée depuis JSON.
 * Voir data/wmod/items/*.json.
 *
 * Types supportés :
 *   - "item"                : matériau simple (ingot, gem...)
 *   - "sword" / "pickaxe" / "axe" / "shovel" / "hoe" : outils / armes
 *   - "helmet" / "chestplate" / "leggings" / "boots" : pièces d'armure
 *   - "block"               : bloc plein
 *   - "ore"                 : bloc minerai qui drop XP (cf. xp_min/xp_max)
 */
public class ItemConfig {
    public String type;
    /** ID d'un matériau, ex: "wmod:wmod". Requis pour les outils/armures. */
    public String material;

    // --- Pour outils/armes (override des valeurs par défaut vanilla) ---
    public Float  attack_damage;     // dégâts bonus (en plus de ceux du material)
    public Float  attack_speed;      // vitesse d'attaque (négatif = plus lent)

    // --- Pour blocs / minerais ---
    public Float  strength;          // dureté
    public Float  resistance;        // résistance aux explosions
    /** Groupe sonore : stone, deepslate, metal, gravel, gold, copper, etc. */
    public String sound_group;
    public Integer xp_min;           // XP minimum droppée (minerais)
    public Integer xp_max;           // XP maximum droppée

    // --- Restrictions ---
    public Restrictions restrictions;
}