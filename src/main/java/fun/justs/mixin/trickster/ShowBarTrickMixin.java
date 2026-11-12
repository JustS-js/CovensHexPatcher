package fun.justs.mixin.trickster;

import dev.enjarai.trickster.cca.ModEntityComponents;
import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.fragment.NumberFragment;
import dev.enjarai.trickster.spell.trick.misc.ShowBarTrick;
import fun.justs.trickster.PatcherBlunder;
import fun.justs.trickster.TricksterGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(ShowBarTrick.class)
public abstract class ShowBarTrickMixin {
    @Inject(method = "run", remap = false, at = @At("HEAD"))
    private void covenshexpatcher$limit(SpellContext ctx, NumberFragment id, NumberFragment value, Optional<NumberFragment> max,
                                        CallbackInfoReturnable<NumberFragment> cir) {
        var player = ctx.source().getPlayer();
        if (player.isEmpty()) return;
        var bars = ModEntityComponents.BARS.get(player.get()).getBars();
        if (!bars.containsKey(id.asInt()) && bars.size() >= TricksterGuard.MAX_BARS) throw PatcherBlunder.tooManyBars();
    }
}
