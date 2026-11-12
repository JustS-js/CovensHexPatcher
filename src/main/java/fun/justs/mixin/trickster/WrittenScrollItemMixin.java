package fun.justs.mixin.trickster;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.enjarai.trickster.item.WrittenScrollItem;
import dev.enjarai.trickster.spell.execution.ExecutionState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WrittenScrollItem.class)
public abstract class WrittenScrollItemMixin {
    @WrapOperation(method = "use", at = @At(value = "INVOKE", remap = false,
            target = "Ldev/enjarai/trickster/spell/execution/ExecutionState;hasUsedMana()Z"))
    private boolean covenshexpatcher$alwaysSpend(ExecutionState state, Operation<Boolean> original) {
        return true;
    }
}
