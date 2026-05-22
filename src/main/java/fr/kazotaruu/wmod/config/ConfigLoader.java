package fr.kazotaruu.wmod.config;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import fr.kazotaruu.wmod.Wmod;
import fr.kazotaruu.wmod.item.ModArmorMaterials;
import fr.kazotaruu.wmod.item.ModToolMaterial;
import fr.kazotaruu.wmod.restriction.RestrictionManager;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Charge les matériaux et items définis dans les ressources du mod
 * (data/wmod/materials/*.json, data/wmod/items/*.json) et les enregistre dynamiquement.
 *
 * Pour ajouter un nouvel item : dépose un JSON dans data/wmod/items/ et rebuilde.
 */
public class ConfigLoader {
    private static final Gson GSON = new Gson();

    private static final Map<Identifier, MaterialConfig> MATERIALS = new HashMap<>();
    /** Items enregistrés par le mod, dans l'ordre de chargement (utilisé par l'item group). */
    public static final List<Identifier> REGISTERED_ITEMS = new ArrayList<>();

    public static void loadAll() {
        ModContainer container = FabricLoader.getInstance().getModContainer(Wmod.MOD_ID)
                .orElseThrow(() -> new IllegalStateException("Mod container 'wmod' not found"));

        for (Path root : container.getRootPaths()) {
            loadMaterials(root.resolve("data").resolve(Wmod.MOD_ID).resolve("materials"));
        }
        for (Path root : container.getRootPaths()) {
            loadItems(root.resolve("data").resolve(Wmod.MOD_ID).resolve("items"));
        }

        Wmod.LOGGER.info("Loaded {} materials and {} items", MATERIALS.size(), REGISTERED_ITEMS.size());
    }

    // ===== Matériaux =====

    private static void loadMaterials(Path dir) {
        if (!Files.isDirectory(dir)) return;
        try (Stream<Path> stream = Files.walk(dir)) {
            stream.filter(p -> p.toString().endsWith(".json"))
                  .sorted(Comparator.comparing(Path::getFileName))
                  .forEach(ConfigLoader::loadMaterial);
        } catch (IOException e) {
            Wmod.LOGGER.error("Cannot walk materials dir {}", dir, e);
        }
    }

    private static void loadMaterial(Path file) {
        String name = stripJson(file.getFileName().toString());
        try (Reader r = Files.newBufferedReader(file)) {
            MaterialConfig cfg = GSON.fromJson(r, MaterialConfig.class);
            MATERIALS.put(Identifier.fromNamespaceAndPath(Wmod.MOD_ID, name), cfg);
        } catch (IOException | JsonSyntaxException e) {
            Wmod.LOGGER.error("Failed to load material '{}'", name, e);
        }
    }

    // ===== Items =====

    private static void loadItems(Path dir) {
        if (!Files.isDirectory(dir)) return;
        try (Stream<Path> stream = Files.walk(dir)) {
            stream.filter(p -> p.toString().endsWith(".json"))
                  .sorted(Comparator.comparing(Path::getFileName))
                  .forEach(ConfigLoader::loadItem);
        } catch (IOException e) {
            Wmod.LOGGER.error("Cannot walk items dir {}", dir, e);
        }
    }

    private static void loadItem(Path file) {
        String name = stripJson(file.getFileName().toString());
        try (Reader r = Files.newBufferedReader(file)) {
            ItemConfig cfg = GSON.fromJson(r, ItemConfig.class);
            register(name, cfg);
        } catch (Exception e) {
            Wmod.LOGGER.error("Failed to load item '{}'", name, e);
        }
    }

    private static String stripJson(String s) {
        return s.endsWith(".json") ? s.substring(0, s.length() - 5) : s;
    }

    // ===== Enregistrement =====

    private static void register(String name, ItemConfig cfg) {
        Identifier itemId = Identifier.fromNamespaceAndPath(Wmod.MOD_ID, name);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, itemId);

        Item item;

        String type = cfg.type == null ? "item" : cfg.type.toLowerCase(Locale.ROOT);
        switch (type) {
            case "item" -> item = new Item(new Item.Properties().setId(itemKey));

            case "sword"   -> item = new Item(toolSettings(itemKey, cfg, "sword"));
            case "pickaxe" -> item = new Item(toolSettings(itemKey, cfg, "pickaxe"));
            case "axe"     -> item = new Item(toolSettings(itemKey, cfg, "axe"));
            case "shovel"  -> item = new Item(toolSettings(itemKey, cfg, "shovel"));
            case "hoe"     -> item = new Item(toolSettings(itemKey, cfg, "hoe"));

            case "helmet"     -> item = new Item(armorSettings(itemKey, cfg, ArmorType.HELMET));
            case "chestplate" -> item = new Item(armorSettings(itemKey, cfg, ArmorType.CHESTPLATE));
            case "leggings"   -> item = new Item(armorSettings(itemKey, cfg, ArmorType.LEGGINGS));
            case "boots"      -> item = new Item(armorSettings(itemKey, cfg, ArmorType.BOOTS));

            case "block", "ore" -> item = registerBlock(name, itemId, itemKey, cfg, "ore".equals(type));

            default -> throw new IllegalArgumentException("Type d'item inconnu '" + cfg.type + "' pour " + name);
        }

        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        REGISTERED_ITEMS.add(itemId);

        if (cfg.restrictions != null) {
            RestrictionManager.register(itemId, cfg.restrictions);
        }
    }

    private static Item.Properties toolSettings(ResourceKey<Item> key, ItemConfig cfg, String tool) {
        ToolMaterial mat = ModToolMaterial.fromConfig(getMaterial(cfg).tool);
        float atk = cfg.attack_damage != null ? cfg.attack_damage : 3.0F;
        float spd = cfg.attack_speed  != null ? cfg.attack_speed  : -2.4F;
        Item.Properties s = new Item.Properties().setId(key);
        return switch (tool) {
            case "sword"   -> s.sword(mat, atk, spd);
            case "pickaxe" -> s.pickaxe(mat, atk, spd);
            case "axe"     -> s.axe(mat, atk, spd);
            case "shovel"  -> s.shovel(mat, atk, spd);
            case "hoe"     -> s.hoe(mat, atk, spd);
            default        -> s;
        };
    }

    private static Item.Properties armorSettings(ResourceKey<Item> key, ItemConfig cfg, ArmorType slot) {
        ArmorMaterial mat = ModArmorMaterials.fromConfig(getMaterial(cfg).armor);
        return new Item.Properties().setId(key).humanoidArmor(mat, slot);
    }

    private static Item registerBlock(String name, Identifier itemId, ResourceKey<Item> itemKey, ItemConfig cfg, boolean isOre) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, itemId);

        float strength    = cfg.strength    != null ? cfg.strength    : 3.0F;
        float resistance  = cfg.resistance  != null ? cfg.resistance  : 3.0F;
        SoundType sg = parseSoundGroup(cfg.sound_group);

        BlockBehaviour.Properties bs = BlockBehaviour.Properties.of()
                .strength(strength, resistance)
                .sound(sg)
                .requiresCorrectToolForDrops()
                .setId(blockKey);

        Block block;
        if (isOre) {
            int min = cfg.xp_min != null ? cfg.xp_min : 0;
            int max = cfg.xp_max != null ? cfg.xp_max : Math.max(min, 0);
            block = new DropExperienceBlock(UniformInt.of(min, max), bs);
        } else {
            block = new Block(bs);
        }
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

        return new BlockItem(block, new Item.Properties().setId(itemKey));
    }

    private static MaterialConfig getMaterial(ItemConfig cfg) {
        if (cfg.material == null) throw new IllegalArgumentException("Champ 'material' manquant");
        MaterialConfig m = MATERIALS.get(Identifier.tryParse(cfg.material));
        if (m == null) throw new IllegalArgumentException("Matériau introuvable: " + cfg.material);
        return m;
    }

    private static SoundType parseSoundGroup(String name) {
        if (name == null) return SoundType.STONE;
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "deepslate" -> SoundType.DEEPSLATE;
            case "metal"     -> SoundType.METAL;
            case "gravel"    -> SoundType.GRAVEL;
            case "wood"      -> SoundType.WOOD;
            case "sand"      -> SoundType.SAND;
            case "glass"     -> SoundType.GLASS;
            case "wool"      -> SoundType.WOOL;
            case "amethyst"  -> SoundType.AMETHYST;
            case "copper"    -> SoundType.COPPER;
            default          -> SoundType.STONE;
        };
    }
}