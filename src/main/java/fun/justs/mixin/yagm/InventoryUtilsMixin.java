package fun.justs.mixin.yagm;

import fun.justs.yagm.YagmGuard;
import it.hurts.sskirillss.yagm.util.InventoryUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryUtils.class)
public abstract class InventoryUtilsMixin {
    @Inject(method = "savePlayerInventory", at = @At("HEAD"), remap = false)
    private static void covenshexpatcher$applyDropRules(Player player, CallbackInfoReturnable<CompoundTag> cir) {
        YagmGuard.beforeSave(player);
    }
}
