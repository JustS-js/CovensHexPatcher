package fun.justs.mixin.sophisticated;

import fun.justs.sophisticated.SophGuard;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedstorage.block.StorageBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.StorageSettingsContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SettingsContainerMenu.class)
public abstract class SettingsContainerMenuMixin {
    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$realValidity(Player player, CallbackInfoReturnable<Boolean> cir) {
        Object self = this;
        if (self instanceof StorageSettingsContainerMenu storage) {
            var pos = storage.getBlockPosition();
            cir.setReturnValue(SophGuard.withinStorageMenuRange(player, pos)
                    && player.level().getBlockEntity(pos) instanceof StorageBlockEntity);
        } else if (self instanceof BackpackSettingsContainerMenu backpack) {
            cir.setReturnValue(((BackpackSettingsContainerMenuAccessor) backpack).covenshexpatcher$getBackpackContext().canInteractWith(player));
        }
    }
}
