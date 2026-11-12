package fun.justs.mixin.trickster;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.enjarai.trickster.spell.EvaluationResult;
import dev.enjarai.trickster.spell.Fragment;
import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.trick.Trick;
import dev.enjarai.trickster.spell.type.Signature;
import fun.justs.trickster.PatcherBlunder;
import fun.justs.trickster.TrickScope;
import fun.justs.trickster.TricksterGuard;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Trick.class)
public abstract class TrickMixin {
    @WrapMethod(method = "activate", remap = false)
    private EvaluationResult covenshexpatcher$scope(SpellContext ctx, List<Fragment> fragments, Operation<EvaluationResult> original) {
        TrickScope scope = TrickScope.begin(ctx);
        try {
            return original.call(ctx, fragments);
        } finally {
            TrickScope.end(scope);
        }
    }

    @WrapOperation(method = "activate", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Ldev/enjarai/trickster/spell/type/Signature;run(Ldev/enjarai/trickster/spell/trick/Trick;Ldev/enjarai/trickster/spell/SpellContext;Ljava/util/List;)Ldev/enjarai/trickster/spell/EvaluationResult;"))
    private EvaluationResult covenshexpatcher$depth(Signature<?> signature, Trick<?> trick, SpellContext ctx, List<Fragment> fragments, Operation<EvaluationResult> original) {
        EvaluationResult result = original.call(signature, trick, ctx, fragments);
        if (result instanceof Fragment f && TricksterGuard.tooDeep(f, TricksterGuard.MAX_DEPTH)) throw PatcherBlunder.tooDeep();
        return result;
    }

    @Inject(method = "expectCanBuild", remap = false, at = @At("HEAD"))
    private void covenshexpatcher$blockSource(SpellContext ctx, BlockPos[] positions, CallbackInfo ci) {
        if (ctx.source().getPlayer().isEmpty()) TricksterGuard.checkBlockSource(ctx, positions);
    }
}
