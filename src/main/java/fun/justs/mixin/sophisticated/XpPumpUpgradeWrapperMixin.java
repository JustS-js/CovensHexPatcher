package fun.justs.mixin.sophisticated;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fun.justs.sophisticated.SophGuard;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.upgrades.xppump.XpPumpUpgradeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = XpPumpUpgradeWrapper.class, remap = false)
public abstract class XpPumpUpgradeWrapperMixin {
    @WrapOperation(method = {
            "tryFillTankWithPlayerExperience(Lnet/minecraft/world/entity/player/Player;Lnet/p3pp3rf1y/sophisticatedcore/api/IStorageFluidHandler;IZ)V",
            "tryGivePlayerExperienceFromTank(Lnet/minecraft/world/entity/player/Player;Lnet/p3pp3rf1y/sophisticatedcore/api/IStorageFluidHandler;IZ)V"
    }, at = @At(value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedcore/util/XpHelper;getExperienceForLevel(I)I"))
    private int covenshexpatcher$realPointsForLevel(int level, Operation<Integer> original, @Local(argsOnly = true, name = "player") Player player) {
        return SophGuard.xpPointsForLevel(player, level);
    }

    @WrapOperation(method = {
            "tryFillTankWithPlayerExperience(Lnet/minecraft/world/entity/player/Player;Lnet/p3pp3rf1y/sophisticatedcore/api/IStorageFluidHandler;IZ)V",
            "tryGivePlayerExperienceFromTank(Lnet/minecraft/world/entity/player/Player;Lnet/p3pp3rf1y/sophisticatedcore/api/IStorageFluidHandler;IZ)V"
    }, at = @At(value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedcore/util/XpHelper;getPlayerTotalExperience(Lnet/minecraft/world/entity/player/Player;)I", remap = true))
    private int covenshexpatcher$realPlayerPoints(Player player, Operation<Integer> original) {
        return SophGuard.xpRealPoints(player);
    }
}
