package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.blocks.entity.AltarBlockEntity;
import net.favouriteless.enchanted.common.enchanted.stateobservers.AltarStateObserver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = AltarBlockEntity.class, remap = false)
public interface AltarBlockEntityAccessor {
    @Accessor("stateObserver")
    AltarStateObserver covenshexpatcher$getStateObserver();

    @Accessor("stateObserver")
    void covenshexpatcher$setStateObserver(AltarStateObserver observer);
}
