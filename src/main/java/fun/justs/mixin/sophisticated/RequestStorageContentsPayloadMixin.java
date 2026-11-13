package fun.justs.mixin.sophisticated;

import fun.justs.sophisticated.SophGuard;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.p3pp3rf1y.sophisticatedstorage.network.RequestStorageContentsPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RequestStorageContentsPayload.class, remap = false)
public abstract class RequestStorageContentsPayloadMixin {
    @Inject(method = "handlePayload", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$onlyVisible(RequestStorageContentsPayload payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        if (!SophGuard.canSeeStorageUuid(context.player(), payload.storageUuid())) ci.cancel();
    }
}
