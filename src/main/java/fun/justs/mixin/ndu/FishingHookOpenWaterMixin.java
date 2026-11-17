package fun.justs.mixin.ndu;

import com.scouter.netherdepthsupgrade.entity.entities.LavaFishingBobberEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(FishingHook.class)
public abstract class FishingHookOpenWaterMixin {
    @Inject(method = "isOpenWaterFishing", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$openLava(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LavaFishingBobberEntity) {
            cir.setReturnValue(((LavaFishingBobberAccessor) this).covenshexpatcher$openLava());
        }
    }
}
