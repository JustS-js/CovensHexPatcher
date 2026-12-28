package fun.justs.client.mixin.lunatrick;

import bluemoonjune.lunatrick.item.component.AddonComponents;
import dev.enjarai.trickster.spell.Fragment;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Run after Lunatrick has merged its accessory predicate into the keyboard handler.
@Mixin(value = KeyboardHandler.class, priority = 500)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "@lunatrick:gesture", at = @At("HEAD"), cancellable = true, remap = false)
    private static void covenshexpatcher$skipUnboundAccessory(
            Fragment fragment, ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        if (stack.get(AddonComponents.GESTURES) == null) {
            result.setReturnValue(false);
        }
    }
}
