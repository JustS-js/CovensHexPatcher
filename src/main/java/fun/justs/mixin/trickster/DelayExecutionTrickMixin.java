package fun.justs.mixin.trickster;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.enjarai.trickster.spell.execution.ExecutionState;
import dev.enjarai.trickster.spell.trick.misc.DelayExecutionTrick;
import fun.justs.trickster.TricksterGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DelayExecutionTrick.class)
public abstract class DelayExecutionTrickMixin {
    @WrapOperation(method = "run", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Ldev/enjarai/trickster/spell/execution/ExecutionState;addDelay(I)V"))
    private void covenshexpatcher$clamp(ExecutionState state, int amount, Operation<Void> original) {
        original.call(state, Math.max(0, Math.min(TricksterGuard.MAX_DELAY, amount)));
    }
}
