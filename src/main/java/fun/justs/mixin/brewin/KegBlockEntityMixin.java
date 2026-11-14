package fun.justs.mixin.brewin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import umpaz.brewinandchewin.common.block.entity.KegBlockEntity;
import umpaz.brewinandchewin.common.container.AbstractedFluidTank;
import umpaz.brewinandchewin.common.crafting.KegPouringRecipe;
import umpaz.brewinandchewin.platform.BnCPlatformHelper;

import java.util.Optional;

@Mixin(KegBlockEntity.class)
public abstract class KegBlockEntityMixin {
    @Shadow(remap = false) @Final private AbstractedFluidTank fluidTank;

    // ordinal 1: javac put the draining branch (ordinal 0, bounded by the tank amount) first in the bytecode
    @WrapOperation(method = "fluidExtract", remap = false,
            at = @At(value = "INVOKE", ordinal = 1, remap = true, target = "Lnet/minecraft/util/Mth;clamp(JJJ)J"))
    private long covenshexpatcher$onlyFreeSpace(long value, long min, long max, Operation<Long> original,
                                                @Local(ordinal = 0) Optional<KegPouringRecipe> recipe) {
        long result = original.call(value, min, max);
        if (recipe.isEmpty()) return result;
        long perContainer = recipe.get().getLoaderAmount();
        if (perContainer <= 0) return result;
        long free = (this.fluidTank.getFluidCapacity() - this.fluidTank.getAbstractedFluid().amount()) / perContainer;
        return Math.max(0, Math.min(result, free));
    }

    @WrapOperation(method = "fluidExtract", remap = false,
            at = @At(value = "INVOKE", ordinal = 0, remap = true,
                    target = "Lumpaz/brewinandchewin/platform/BnCPlatformHelper;getFluidContainerFromItem(Lnet/minecraft/world/item/ItemStack;)Lumpaz/brewinandchewin/common/container/AbstractedFluidTank;"))
    private AbstractedFluidTank covenshexpatcher$noForeignContainers(BnCPlatformHelper helper, ItemStack stack, Operation<AbstractedFluidTank> original) {
        return null;
    }
}
