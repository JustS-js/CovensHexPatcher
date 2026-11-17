package fun.justs.mixin.ndu;

import com.scouter.netherdepthsupgrade.entity.entities.LavaFishingBobberEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LavaFishingBobberEntity.class)
public interface LavaFishingBobberAccessor {
    @Accessor(value = "openLava", remap = false)
    boolean covenshexpatcher$openLava();
}
