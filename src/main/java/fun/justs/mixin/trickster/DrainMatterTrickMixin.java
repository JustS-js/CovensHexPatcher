package fun.justs.mixin.trickster;

import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.fragment.NumberFragment;
import dev.enjarai.trickster.spell.fragment.VectorFragment;
import dev.enjarai.trickster.spell.trick.mana.DrainMatterTrick;
import fun.justs.trickster.TricksterGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DrainMatterTrick.class)
public abstract class DrainMatterTrickMixin {
    @Inject(method = "run", remap = false, at = @At("HEAD"))
    private void covenshexpatcher$canBuild(SpellContext ctx, VectorFragment pos, CallbackInfoReturnable<NumberFragment> cir) {
        TricksterGuard.checkBuild(ctx, pos.toBlockPos());
    }
}
