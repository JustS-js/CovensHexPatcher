package fun.justs.mixin.scriptor;

import com.ssblur.unfocused.extension.MinecraftServerExtension;
import fun.justs.scriptor.ScriptorGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;


@Mixin(value = MinecraftServerExtension.class, remap = false)
public class MinecraftServerExtensionMixin {
    @ModifyVariable(method = "runOnce", at = @At("HEAD"), argsOnly = true)
    private Runnable covenshexpatcher$catchErrors(Runnable runnable) {
        return () -> {
            try {
                runnable.run();
            } catch (RuntimeException e) {
                ScriptorGuard.LOG.warn("Exception in Scriptor's runnable: {}", e.toString());
            }
        };
    }
}
