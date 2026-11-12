package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.enchanted.circle_magic.rites.LocationTargetRite;
import net.favouriteless.enchanted.common.enchanted.circle_magic.rites.ProtectionRite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ProtectionRite.class, remap = false)
public abstract class ProtectionRiteMixin extends LocationTargetRite {
    protected ProtectionRiteMixin(BaseRiteParams baseParams, RiteParams params) {
        super(baseParams, params);
    }

    @Inject(method = "onStop", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$skipWithoutTarget(RiteParams params, CallbackInfo ci) {
        if (targetLevel == null || targetPos == null) ci.cancel();
    }
}
