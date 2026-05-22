package fr.kazotaruu.wmod.mixin;

import fr.kazotaruu.wmod.restriction.RestrictionManager;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Refuse l'insertion d'items restreints dans les slots d'ender chest.
 * Le slot rejette directement la pose (l'item reste dans le curseur).
 */
@Mixin(Slot.class)
public abstract class SlotEnderChestMixin {

    @Shadow @Final public Container container;

    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void wmod$blockRestrictedInEnderChest(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (this.container instanceof PlayerEnderChestContainer
                && !stack.isEmpty()
                && !RestrictionManager.canGoInEnderChest(stack)) {
            cir.setReturnValue(false);
        }
    }
}