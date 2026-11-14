package fun.justs.mixin.artistry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fun.justs.artistry.ArtistryGuard;
import iliiasik.artistry.network.CanvasEnterRequestC2SPacket;
import iliiasik.artistry.network.CanvasViewC2SPacket;
import iliiasik.artistry.network.ServerPacketHandlers;
import iliiasik.artistry.network.UploadImageC2SPacket;
import iliiasik.artistry.server.ImageStorage;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(ServerPacketHandlers.class)
public abstract class ServerPacketHandlersMixin {
    @Inject(method = "onCanvasView", at = @At("HEAD"), cancellable = true, remap = false)
    private static void covenshexpatcher$viewNearby(CanvasViewC2SPacket payload, ServerPlayer player, CallbackInfo ci) {
        boolean allowed = payload.open() ? ArtistryGuard.canReach(player, payload.pos()) : player.level().isLoaded(payload.pos());
        if (!allowed) ci.cancel();
    }

    @Inject(method = "onCanvasEnterRequest", at = @At("HEAD"), cancellable = true, remap = false)
    private static void covenshexpatcher$enterNearby(CanvasEnterRequestC2SPacket payload, ServerPlayer player, CallbackInfo ci) {
        if (!ArtistryGuard.canReach(player, payload.pos())) ci.cancel();
    }

    @Inject(method = "onUploadImage", at = @At("HEAD"), cancellable = true, remap = false)
    private static void covenshexpatcher$quota(UploadImageC2SPacket payload, ServerPlayer player, CallbackInfo ci) {
        if (!ArtistryGuard.mayStore(player, payload.bytes())) ci.cancel();
    }

    @WrapOperation(method = "onUploadImage", remap = false,
            at = @At(value = "INVOKE", remap = false, target = "Liliiasik/artistry/server/ImageStorage;save([B)Ljava/util/UUID;"))
    private static UUID covenshexpatcher$countStored(byte[] bytes, Operation<UUID> original, @Local(argsOnly = true) ServerPlayer player) {
        boolean wasNew = !ImageStorage.exists(ImageStorage.idOf(bytes));
        UUID id = original.call(bytes);
        ArtistryGuard.stored(player, bytes.length, wasNew);
        return id;
    }
}
