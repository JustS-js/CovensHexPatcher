package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.blocks.altar.AltarBlock;
import net.favouriteless.enchanted.common.blocks.entity.AltarBlockEntity;
import net.favouriteless.enchanted.common.enchanted.stateobservers.AltarStateObserver;
import net.favouriteless.stateobserver.api.StateObserverManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AltarBlock.class)
public abstract class AltarBlockMixin {
    @Inject(method = "onRemove", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;removeBlockEntity(Lnet/minecraft/core/BlockPos;)V"))
    private void covenshexpatcher$dropObserver(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving, CallbackInfo ci) {
        if (level.isClientSide || !(level.getBlockEntity(pos) instanceof AltarBlockEntity be)) return;
        AltarBlockEntityAccessor accessor = (AltarBlockEntityAccessor) be;
        AltarStateObserver observer = accessor.covenshexpatcher$getStateObserver();
        if (observer != null) {
            StateObserverManager.get().removeObserver(observer);
            accessor.covenshexpatcher$setStateObserver(null);
        }
    }
}
