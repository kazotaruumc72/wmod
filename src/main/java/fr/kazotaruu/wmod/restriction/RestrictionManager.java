package fr.kazotaruu.wmod.restriction;

import fr.kazotaruu.wmod.config.Restrictions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

/**
 * Map statique des restrictions par item ID.
 * Peuplée par ConfigLoader au démarrage du mod.
 */
public class RestrictionManager {
    private static final Map<Identifier, Restrictions> ITEMS = new HashMap<>();

    public static void register(Identifier itemId, Restrictions r) {
        if (r != null) ITEMS.put(itemId, r);
    }

    public static Restrictions get(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Restrictions.NONE;
        return ITEMS.getOrDefault(BuiltInRegistries.ITEM.getKey(stack.getItem()), Restrictions.NONE);
    }

    public static boolean isAllowedInDimension(ItemStack stack, Level world) {
        if (stack == null || stack.isEmpty()) return true;
        Restrictions r = get(stack);
        if (r == Restrictions.NONE) return true;
        return r.isDimensionAllowed(world.dimension().identifier());
    }

    public static boolean isAllowedInDimension(ItemStack stack, Identifier dimensionId) {
        if (stack == null || stack.isEmpty()) return true;
        return get(stack).isDimensionAllowed(dimensionId);
    }

    public static boolean canGoInEnderChest(ItemStack stack) {
        return get(stack).allow_in_ender_chest;
    }

    public static boolean hasAny(Identifier itemId) {
        return ITEMS.containsKey(itemId);
    }
}