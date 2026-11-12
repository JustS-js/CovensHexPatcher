package fun.justs.mixin.trickster;

import dev.enjarai.trickster.cca.PinnedChunksComponent;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PinnedChunksComponent.class)
public interface PinnedChunksComponentAccessor {
    @Accessor(value = "pins", remap = false)
    Long2IntMap covenshexpatcher$pins();
}
