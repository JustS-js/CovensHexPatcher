package fun.justs.mixin.gateways;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.conczin.immersive_gateways.data.PortalDataManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.border.WorldBorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PortalDataManager.class)
public abstract class PortalDataManagerMixin {
    @Unique
    private static final int covenshexpatcher$BORDER_MARGIN = 64;

    @WrapOperation(method = "search", remap = false,
            at = @At(value = "NEW", remap = true, target = "(III)Lnet/minecraft/core/BlockPos;"))
    private static BlockPos covenshexpatcher$pickInsideBorder(int x, int y, int z, Operation<BlockPos> original,
                                                             @Local(argsOnly = true) ServerLevel level) {
        WorldBorder border = level.getWorldBorder();
        int m = covenshexpatcher$BORDER_MARGIN;
        double minX = border.getMinX() + m, maxX = border.getMaxX() - m;
        double minZ = border.getMinZ() + m, maxZ = border.getMaxZ() - m;
        if (minX < maxX && minZ < maxZ) {
            x = Mth.floor(Mth.clamp(x, minX, maxX));
            z = Mth.floor(Mth.clamp(z, minZ, maxZ));
        }
        return original.call(x, y, z);
    }

    @WrapOperation(method = "search", remap = false,
            at = @At(value = "INVOKE", remap = true,
                    target = "Lnet/conczin/immersive_gateways/data/PortalDataManager;placeStructure(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;ZZZ)Lnet/minecraft/core/BlockPos;"))
    private static BlockPos covenshexpatcher$alwaysCheckBorder(ServerLevel level, BlockPos pos, boolean useFallback, boolean checkInhabitedTime,
                                                              boolean checkWorldBorder, Operation<BlockPos> original) {
        return original.call(level, pos, useFallback, checkInhabitedTime, true);
    }
}
