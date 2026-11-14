package fun.justs.mixin.brewin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import umpaz.brewinandchewin.common.block.entity.container.KegMenu;
import umpaz.brewinandchewin.common.crafting.KegFermentingRecipe;
import umpaz.brewinandchewin.integration.jei.transfer.FermentingTransferServer;

import java.util.ArrayList;
import java.util.List;

@Mixin(FermentingTransferServer.class)
public abstract class FermentingTransferServerMixin {
    @Inject(method = "extractFromFluidTank", at = @At("RETURN"), cancellable = true, remap = false)
    private static void covenshexpatcher$returnUnused(Level level, List<ItemStack> stacks, KegMenu menu, boolean insert,
                                                     KegFermentingRecipe recipe, CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> result = cir.getReturnValue();
        List<ItemStack> fixed = null;
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) continue;
            boolean returned = false;
            for (ItemStack r : result) if (r == stack) { returned = true; break; }
            if (!returned) {
                if (fixed == null) fixed = new ArrayList<>(result);
                fixed.add(stack);
            }
        }
        if (fixed != null) cir.setReturnValue(fixed);
    }
}
