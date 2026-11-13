package fun.justs.mixin.sophisticated;

import fun.justs.sophisticated.SophGuard;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.p3pp3rf1y.sophisticatedbackpacks.network.RequestBackpackInventoryContentsPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RequestBackpackInventoryContentsPayload.class, remap = false)
public abstract class RequestBackpackInventoryContentsPayloadMixin {
    @Inject(method = "handlePayload", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$onlyVisible(RequestBackpackInventoryContentsPayload payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        if (!SophGuard.canSeeStorageUuid(context.player(), payload.backpackUuid())) ci.cancel();
    }
}
