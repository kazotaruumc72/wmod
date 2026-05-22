package fr.kazotaruu.wmod.mixin;

import fr.kazotaruu.wmod.config.Restrictions;
import fr.kazotaruu.wmod.restriction.RestrictionManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.portal.TeleportTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Annule la téléportation d'un joueur si un item de son inventaire est interdit
 * dans la dimension de destination.
 */
@Mixin(ServerPlayer.class)
public abstract class PlayerTeleportMixin {

    @Inject(method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/world/entity/Entity;",
            at = @At("HEAD"),
            cancellable = true)
    private void wmod$blockRestrictedDimensionTeleport(TeleportTransition target, CallbackInfoReturnable<Entity> cir) {
        ServerPlayer self = (ServerPlayer)(Object)this;
        ServerLevel dest = target.newLevel();
        Identifier destId = dest.dimension().identifier();

        // Même dimension : pas un changement, on laisse passer
        if (self.level().dimension().identifier().equals(destId)) return;

        Inventory inv = self.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && !RestrictionManager.isAllowedInDimension(stack, destId)) {
                Restrictions r = RestrictionManager.get(stack);
                self.sendSystemMessage(Component.literal(r.dimension_message), false);
                cir.setReturnValue(null);
                return;
            }
        }
    }
}