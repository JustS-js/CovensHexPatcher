package fun.justs.mixin.scriptor;

import com.ssblur.scriptor.helpers.targetable.Targetable;
import com.ssblur.scriptor.word.descriptor.target.OffsetDescriptor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = OffsetDescriptor.class, remap = false)
public class OffsetDescriptorMixin {
    private static final int COVENSHEXPATCHER$MAX_TARGETS = 256;

    @Inject(method = "modifyTargets", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$limitTargets(List<Targetable> targets, Targetable owner, CallbackInfoReturnable<List<Targetable>> cir) {
        if (targets.size() >= COVENSHEXPATCHER$MAX_TARGETS) cir.setReturnValue(targets);
    }
}
