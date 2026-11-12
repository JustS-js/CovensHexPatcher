package fun.justs.mixin.trickster;

import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.fragment.EntityFragment;
import dev.enjarai.trickster.spell.fragment.NumberFragment;
import dev.enjarai.trickster.spell.fragment.VectorFragment;
import dev.enjarai.trickster.spell.trick.entity.ChangeWeightTrick;
import fun.justs.trickster.TricksterGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChangeWeightTrick.class)
public abstract class ChangeWeightTrickMixin {
    @Inject(method = "change(Ldev/enjarai/trickster/spell/SpellContext;Ldev/enjarai/trickster/spell/fragment/VectorFragment;Ldev/enjarai/trickster/spell/fragment/NumberFragment;)Ldev/enjarai/trickster/spell/fragment/EntityFragment;",
            remap = false, at = @At("HEAD"))
    private void covenshexpatcher$canBuild(SpellContext ctx, VectorFragment target, NumberFragment weight, CallbackInfoReturnable<EntityFragment> cir) {
        TricksterGuard.checkBuild(ctx, target.toBlockPos());
    }
}
