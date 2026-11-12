package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.enchanted.circle_magic.rites.Rite;
import net.favouriteless.enchanted.common.enchanted.circle_magic.rites.TransposeBlocksRite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TransposeBlocksRite.class, remap = false)
public abstract class TransposeBlocksRiteMixin {
    @Inject(method = "onTick", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$stopWhenOutOfPoints(Rite.RiteParams params, CallbackInfoReturnable<Boolean> cir) {
        if (params.ticks() >= ((Rite) (Object) this).getType().getInteriorPoints().size()) cir.setReturnValue(false);
    }
}
