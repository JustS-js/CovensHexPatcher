package fun.justs.mixin.yagm;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.hurts.sskirillss.yagm.block.GraveStoneBlock;
import it.hurts.sskirillss.yagm.block.entity.GraveStoneBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GraveStoneBlock.class)
public abstract class GraveStoneBlockMixin {
    @WrapOperation(method = "startFalling", remap = false,
            at = @At(value = "INVOKE", ordinal = 0, remap = true,
                    target = "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean covenshexpatcher$keepGraveOverVoid(ServerLevel level, BlockPos pos, boolean isMoving, Operation<Boolean> original) {
        if (level.getBlockEntity(pos) instanceof GraveStoneBlockEntity grave) {
            grave.setSuppressDropsOnRemove(false);
            grave.setVoidRecovery(true);
            return false;
        }
        return original.call(level, pos, isMoving);
    }
}
