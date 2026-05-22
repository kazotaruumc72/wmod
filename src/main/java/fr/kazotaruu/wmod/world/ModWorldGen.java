package fr.kazotaruu.wmod.world;

import fr.kazotaruu.wmod.Wmod;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Ajoute les minerais du mod aux biomes vanilla.
 *
 * Les paramètres réels de génération (taille des veines, fréquence, hauteurs) sont
 * dans les JSON :
 *   - data/wmod/worldgen/configured_feature/<ore>.json
 *   - data/wmod/worldgen/placed_feature/<ore>.json
 *
 * Pour ajouter un nouveau minerai : crée les deux JSON ci-dessus, puis ajoute son
 * id dans ORE_IDS.
 */
public class ModWorldGen {

    private static final String[] ORE_IDS = {
            "amethyst_ore",
            "arcanite_ore",
            "citrine_ore",
            "malachite_ore",
            "obsidienne_ore",
            "wmod_ore"
    };

    public static void register() {
        for (String id : ORE_IDS) {
            ResourceKey<PlacedFeature> key = ResourceKey.create(
                    Registries.PLACED_FEATURE,
                    Identifier.fromNamespaceAndPath(Wmod.MOD_ID, id)
            );
            BiomeModifications.addFeature(
                    BiomeSelectors.foundInOverworld(),
                    GenerationStep.Decoration.UNDERGROUND_ORES,
                    key
            );
        }
        Wmod.LOGGER.info("Worldgen registered for {} ore features", ORE_IDS.length);
    }
}