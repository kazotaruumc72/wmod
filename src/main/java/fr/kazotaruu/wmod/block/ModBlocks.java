package fr.kazotaruu.wmod.block;

import fr.kazotaruu.wmod.Wmod;

/**
 * Les blocs sont aussi définis via JSON dans data/wmod/items/ (type "block" ou "ore").
 * Voir ConfigLoader.
 */
public class ModBlocks {
    public static void registerModBlocks() {
        Wmod.LOGGER.info("Blocs chargés depuis JSON via ConfigLoader");
    }
}