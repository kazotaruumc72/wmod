package fr.kazotaruu.wmod;

import fr.kazotaruu.wmod.block.ModBlocks;
import fr.kazotaruu.wmod.config.ConfigLoader;
import fr.kazotaruu.wmod.item.ModItemGroups;
import fr.kazotaruu.wmod.item.ModItems;
import fr.kazotaruu.wmod.world.ModWorldGen;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Wmod implements ModInitializer {
    public static final String MOD_ID = "wmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        // 1. Charge tous les matériaux et items depuis data/wmod/{materials,items}/
        ConfigLoader.loadAll();

        // 2. Hooks
        ModItems.registerModItems();
        ModBlocks.registerModBlocks();
        ModItemGroups.registerModItemGroups();
        ModWorldGen.register();

        LOGGER.info("Wmod initialized");
    }
}