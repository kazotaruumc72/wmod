package fr.kazotaruu.wmod.config;

import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.List;

/**
 * Restrictions appliquées à un item (lues depuis le JSON).
 *
 *  - allowedDimensions : liste blanche. Si vide, toutes les dims sont permises.
 *  - deniedDimensions  : liste noire. Vérifiée en premier.
 *  - dimensionMessage  : message affiché si la téléportation est annulée.
 *  - allowInEnderChest : si false, l'item ne peut pas être mis dans un ender chest.
 *  - enderChestMessage : message affiché si l'insertion est refusée.
 */
public class Restrictions {
    public List<String> allowed_dimensions = Collections.emptyList();
    public List<String> denied_dimensions  = Collections.emptyList();
    public String       dimension_message  = "Cet objet est interdit dans cette dimension.";
    public boolean      allow_in_ender_chest = true;
    public String       ender_chest_message  = "Cet objet ne peut pas aller dans un ender chest.";

    public static final Restrictions NONE = new Restrictions();

    /** L'item peut-il exister dans la dimension donnée ? */
    public boolean isDimensionAllowed(Identifier dim) {
        String id = dim.toString();
        if (denied_dimensions != null && denied_dimensions.contains(id)) {
            return false;
        }
        if (allowed_dimensions != null && !allowed_dimensions.isEmpty() && !allowed_dimensions.contains(id)) {
            return false;
        }
        return true;
    }
}