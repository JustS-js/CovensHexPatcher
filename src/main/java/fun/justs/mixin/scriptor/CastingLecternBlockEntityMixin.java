package fun.justs.mixin.scriptor;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.ssblur.scriptor.blockentity.CastingLecternBlockEntity;
import fun.justs.scriptor.ScriptorGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = CastingLecternBlockEntity.class, remap = false)
public class CastingLecternBlockEntityMixin {
    @Shadow
    private int cooldown;

    @WrapMethod(method = "tick")
    private void covenshexpatcher$catchErrors(Operation<Void> original) {
        try {
            original.call();
        } catch (RuntimeException e) {
            cooldown = 200;
            ScriptorGuard.LOG.warn("Scriptor's Lectern skipped cast due to an error: {}", e.toString());
        }
    }
}
