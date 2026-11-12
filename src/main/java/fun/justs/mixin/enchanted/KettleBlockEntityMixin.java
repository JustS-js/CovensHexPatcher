package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.blocks.entity.KettleBlockEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = KettleBlockEntity.class, remap = false)
public abstract class KettleBlockEntityMixin {
    @Inject(method = "addItem", cancellable = true,
            at = @At(value = "INVOKE", target = "Lnet/favouriteless/enchanted/common/blocks/entity/KettleBlockEntity;updateRecipes()V", ordinal = 1, shift = At.Shift.AFTER))
    private void covenshexpatcher$keepRejected(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
