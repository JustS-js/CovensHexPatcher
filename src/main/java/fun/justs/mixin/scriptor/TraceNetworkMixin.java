package fun.justs.mixin.scriptor;

import com.ssblur.scriptor.helpers.targetable.Targetable;
import com.ssblur.scriptor.network.server.TraceNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.UUID;

@Mixin(value = TraceNetwork.class, remap = false)
public class TraceNetworkMixin {
    @Shadow
    private static HashMap<UUID, TraceNetwork.TraceQueue> queue;

    @Inject(method = "validateAndRun", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$checkRun(UUID uuid, Player player, Targetable targetable, CallbackInfo ci) {
        if (uuid == null || !queue.containsKey(uuid)) ci.cancel();
    }

    @Inject(method = "validateAndDrop", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$checkDrop(UUID uuid, Player player, CallbackInfo ci) {
        if (uuid == null || !queue.containsKey(uuid)) ci.cancel();
    }

    @Inject(method = "validateAndRun", at = @At("RETURN"))
    private void covenshexpatcher$forgetAfterRun(UUID uuid, Player player, Targetable targetable, CallbackInfo ci) {
        TraceNetwork.TraceQueue entry = queue.get(uuid);
        if (entry != null && entry.getPlayer() == player) queue.remove(uuid);
    }

    @Inject(method = {"requestTraceData", "requestExtendedTraceData"}, at = @At("HEAD"))
    private void covenshexpatcher$dropDisconnected(CallbackInfo ci) {
        queue.values().removeIf(entry -> entry.getPlayer() instanceof ServerPlayer player && player.hasDisconnected());
    }
}
