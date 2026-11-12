package fun.justs.mixin.mathtricks;

import com.thejebforge.trickster_math_tricks.fragment.QuaternionFragment;
import dev.enjarai.trickster.spell.exception.blunder.NaNBlunder;
import org.joml.Quaterniondc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** К8: normalizing a zero quaternion gave NaN; its text threw NaNBlunder inside catch and crashed the server. */
@Mixin(QuaternionFragment.class)
public abstract class QuaternionFragmentMixin {
    @Inject(method = "<init>", remap = false, at = @At("RETURN"))
    private void covenshexpatcher$finite(Quaterniondc quaternion, CallbackInfo ci) {
        if (!quaternion.isFinite()) throw new NaNBlunder();
    }
}
