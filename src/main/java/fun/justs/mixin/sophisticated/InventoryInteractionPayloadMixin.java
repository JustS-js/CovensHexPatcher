package fun.justs.mixin.sophisticated;

import fun.justs.sophisticated.SophGuard;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.p3pp3rf1y.sophisticatedbackpacks.network.InventoryInteractionPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = InventoryInteractionPayload.class, remap = false)
public abstract class InventoryInteractionPayloadMixin {
    @Inject(method = "handlePayload", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$checkPos(InventoryInteractionPayload payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        if (!SophGuard.canReachBlock(context.player(), payload.pos())) ci.cancel();
    }
}
