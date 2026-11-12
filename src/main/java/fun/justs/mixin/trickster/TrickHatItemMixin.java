package fun.justs.mixin.trickster;

import dev.enjarai.trickster.item.TrickHatItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(TrickHatItem.class)
public abstract class TrickHatItemMixin {
    @ModifyVariable(method = "scrollHat", remap = false, at = @At("HEAD"), argsOnly = true)
    private static float covenshexpatcher$clamp(float delta) {
        if (!Float.isFinite(delta)) return 0f;
        return Math.max(-64f, Math.min(64f, delta));
    }
}
