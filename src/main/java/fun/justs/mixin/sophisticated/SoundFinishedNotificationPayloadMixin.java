package fun.justs.mixin.sophisticated;

import fun.justs.sophisticated.SophGuard;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.SoundFinishedNotificationPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = SoundFinishedNotificationPayload.class, remap = false)
public abstract class SoundFinishedNotificationPayloadMixin {
    @Inject(method = "handlePayload", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$onlyListeners(SoundFinishedNotificationPayload payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        ServerPlayer player = context.player();
        Object perWorld = ServerStorageSoundHandlerAccessor.covenshexpatcher$getKeepAlive().get(player.level().dimension());
        Object info = perWorld instanceof Map<?, ?> m ? m.get(payload.storageUuid()) : null;
        if (info == null) {
            ci.cancel();
            return;
        }
        Vec3 pos = ((KeepAliveInfoAccessor) info).covenshexpatcher$getLastPosition();
        if (pos == null || player.position().distanceToSqr(pos) > SophGuard.SOUND_RANGE * SophGuard.SOUND_RANGE) ci.cancel();
    }
}
