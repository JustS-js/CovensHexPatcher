package fun.justs.mixin.accessories;

import fun.justs.accessories.AccessoriesGuard;
import io.wispforest.accessories.networking.holder.SyncHolderChange;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SyncHolderChange.class)
public abstract class SyncHolderChangeMixin {
    @Inject(method = "handlePacket", at = @At("HEAD"), cancellable = true, remap = false)
    private static void covenshexpatcher$checkValue(SyncHolderChange packet, Player player, CallbackInfo ci) {
        if (!player.level().isClientSide() && !AccessoriesGuard.validHolderValue(packet.property(), packet.data())) {
            ci.cancel();
        }
    }
}
