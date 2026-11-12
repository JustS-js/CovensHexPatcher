package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.blocks.entity.KettleBlockEntity;
import net.favouriteless.enchanted.fabric.common.transfer.KettleInvWrapper;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = KettleInvWrapper.class, remap = false)
public abstract class KettleInvWrapperMixin {
    @Shadow @Final private KettleBlockEntity kettle;

    @Inject(method = "extract", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$bottleRequired(ItemVariant variant, long maxAmount, TransactionContext transaction, CallbackInfoReturnable<Long> cir) {
        KettleBlockEntityAccessor accessor = (KettleBlockEntityAccessor) kettle;
        if (accessor.covenshexpatcher$getRecipes().isEmpty()) accessor.covenshexpatcher$updateRecipes();
        var recipes = accessor.covenshexpatcher$getRecipes();
        if (maxAmount < 1 || (!recipes.isEmpty() && recipes.getFirst().value().requiresBottle())) cir.setReturnValue(0L);
    }
}
