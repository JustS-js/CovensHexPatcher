package fun.justs.mixin.trickster;

import dev.enjarai.trickster.spell.Fragment;
import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.exception.blunder.ExpectedOverweightFragmentBlunder;
import dev.enjarai.trickster.spell.fragment.NumberFragment;
import dev.enjarai.trickster.spell.trick.list.CreateNumberRangeTrick;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(CreateNumberRangeTrick.class)
public abstract class CreateNumberRangeTrickMixin {
    @Inject(method = "run", remap = false, at = @At("HEAD"))
    private void covenshexpatcher$weight(SpellContext ctx, NumberFragment start, NumberFragment end, CallbackInfoReturnable<List<NumberFragment>> cir) {
        long count = (long) end.asInt() - (long) start.asInt();
        if (count <= 0) return;
        long weight = count * NumberFragment.WEIGHT + 16;
        if (weight > Fragment.MAX_WEIGHT) throw new ExpectedOverweightFragmentBlunder((int) Math.min(weight, Integer.MAX_VALUE));
    }
}
