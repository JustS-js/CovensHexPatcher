package fun.justs.mixin.trickster;

import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.exception.blunder.NumberTooSmallBlunder;
import dev.enjarai.trickster.spell.fragment.EntityFragment;
import dev.enjarai.trickster.spell.fragment.EntityTypeFragment;
import dev.enjarai.trickster.spell.fragment.NumberFragment;
import dev.enjarai.trickster.spell.fragment.VectorFragment;
import dev.enjarai.trickster.spell.trick.entity.RangeFindEntityTrick;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(RangeFindEntityTrick.class)
public abstract class RangeFindEntityTrickMixin {
    @Inject(method = "run", remap = false, at = @At("HEAD"))
    private void covenshexpatcher$positive(SpellContext ctx, VectorFragment pos, NumberFragment range, List<EntityTypeFragment> types,
                                           CallbackInfoReturnable<List<EntityFragment>> cir) {
        if (!(range.number() >= 0)) throw new NumberTooSmallBlunder(0);
    }
}
