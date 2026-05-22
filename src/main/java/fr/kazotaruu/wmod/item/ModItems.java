package fr.kazotaruu.wmod.item;

import fr.kazotaruu.wmod.Wmod;

/**
 * L'enregistrement des items est maintenant piloté par les JSON
 * dans data/wmod/items/. Voir ConfigLoader.
 *
 * Pour ajouter un item : dépose un JSON dans data/wmod/items/.
 */
public class ModItems {
    public static void registerModItems() {
        Wmod.LOGGER.info("Items et matériaux chargés depuis JSON via ConfigLoader");
    }
}