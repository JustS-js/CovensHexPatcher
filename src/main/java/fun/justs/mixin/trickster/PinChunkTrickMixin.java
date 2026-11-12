package fun.justs.mixin.trickster;

import dev.enjarai.trickster.cca.ModWorldComponents;
import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.exception.blunder.CannotEditBlockBlunder;
import dev.enjarai.trickster.spell.fragment.VectorFragment;
import dev.enjarai.trickster.spell.trick.misc.PinChunkTrick;
import fun.justs.trickster.PatcherBlunder;
import fun.justs.trickster.TricksterGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PinChunkTrick.class)
public abstract class PinChunkTrickMixin {
    @Inject(method = "run", remap = false, at = @At("HEAD"))
    private void covenshexpatcher$limit(SpellContext ctx, VectorFragment pos, CallbackInfoReturnable<VectorFragment> cir) {
        ServerLevel level = ctx.source().getWorld();
        BlockPos block = pos.toBlockPos();
        if (!level.getWorldBorder().isWithinBounds(block)) throw new CannotEditBlockBlunder(block);
        var pins = ((PinnedChunksComponentAccessor) ModWorldComponents.PINNED_CHUNKS.get(level)).covenshexpatcher$pins();
        if (!pins.containsKey(new ChunkPos(block).toLong()) && pins.size() >= TricksterGuard.MAX_PINS_PER_WORLD) {
            throw PatcherBlunder.tooManyPins();
        }
    }
}
