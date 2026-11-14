package fun.justs.mixin.lootr;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;
import noobanidus.mods.lootr.fabric.network.LootrNetworkingInit;
import noobanidus.mods.lootr.fabric.network.to_server.PacketRequestUpdate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LootrNetworkingInit.class)
public abstract class LootrNetworkingInitMixin {
    /**
     * ЛТ-1: the container status request took any dimension and coordinates and called getBlockEntity there,
     * loading or generating the chunk. A client only asks about containers it can see: same dimension, loaded chunk.
     */
    @Inject(method = "lambda$register$0", at = @At("HEAD"), cancellable = true, remap = false)
    private static void covenshexpatcher$onlyLoaded(PacketRequestUpdate payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        ServerPlayer player = context.player();
        GlobalPos pos = payload.position();
        if (player == null || pos == null || player.level().dimension() != pos.dimension() || !player.level().isLoaded(pos.pos())) {
            ci.cancel();
        }
    }
}
