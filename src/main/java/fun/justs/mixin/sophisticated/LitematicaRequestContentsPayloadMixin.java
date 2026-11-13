package fun.justs.mixin.sophisticated;

import fun.justs.sophisticated.SophGuard;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.p3pp3rf1y.sophisticatedcore.compat.litematica.network.RequestContentsPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RequestContentsPayload.class, remap = false)
public abstract class LitematicaRequestContentsPayloadMixin {
    @Inject(method = "handlePayload", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$rateLimit(RequestContentsPayload payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        if (!SophGuard.litematicaAllowed(context.player())) ci.cancel();
    }
}
