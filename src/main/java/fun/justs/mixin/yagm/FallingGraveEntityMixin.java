package fun.justs.mixin.yagm;

import fun.justs.yagm.YagmGuard;
import it.hurts.sskirillss.yagm.entity.FallingGraveEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingGraveEntity.class)
public abstract class FallingGraveEntityMixin {
    @Shadow(remap = false) private int lifetime;
    @Shadow(remap = false) private boolean graveHandled;
    @Shadow(remap = false) private void placeGrave() { throw new AssertionError(); }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$landEventually(CallbackInfo ci) {
        if (!((Entity) (Object) this).level().isClientSide() && !this.graveHandled && this.lifetime > YagmGuard.FALLING_GRAVE_MAX_TICKS) {
            this.placeGrave();
            ci.cancel();
        }
    }
}
