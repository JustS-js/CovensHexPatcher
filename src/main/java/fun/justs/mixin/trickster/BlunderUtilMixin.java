package fun.justs.mixin.trickster;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.enjarai.trickster.spell.exception.BlunderUtil;
import dev.enjarai.trickster.spell.exception.TricksterEngineException;
import fun.justs.trickster.TricksterGuard;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlunderUtil.class)
public abstract class BlunderUtilMixin {
    @WrapOperation(method = "runCatching(Ldev/enjarai/trickster/spell/execution/source/SpellSource;Ljava/util/function/Supplier;Ljava/util/function/Function;)Ljava/lang/Object;",
            remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Ldev/enjarai/trickster/spell/exception/TricksterEngineException;createMessageWithTrace()Lnet/minecraft/network/chat/MutableComponent;"))
    private static MutableComponent covenshexpatcher$safeMessage(TricksterEngineException e, Operation<MutableComponent> original) {
        try {
            return original.call(e);
        } catch (Throwable t) {
            TricksterGuard.LOG.warn("Could not build spell error text: {}", t.toString());
            return Component.literal("Spell failed: " + e.getClass().getSimpleName());
        }
    }
}
