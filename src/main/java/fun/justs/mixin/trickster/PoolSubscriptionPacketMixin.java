package fun.justs.mixin.trickster;

import dev.enjarai.trickster.cca.ModGlobalComponents;
import dev.enjarai.trickster.cca.SharedManaComponent;
import dev.enjarai.trickster.net.PoolSubscriptionPacket;
import fun.justs.trickster.TricksterGuard;
import io.wispforest.owo.network.ServerAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mixin(PoolSubscriptionPacket.class)
public abstract class PoolSubscriptionPacketMixin {
    @Shadow(remap = false) public abstract Set<UUID> subscriptions();

    @Inject(method = "handleServer", remap = false, at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$limited(ServerAccess access, CallbackInfo ci) {
        ci.cancel();
        ServerPlayer player = access.player();
        MinecraftServer server = access.runtime();
        SharedManaComponent tracker = ModGlobalComponents.SHARED_MANA.get(server.getScoreboard());
        SharedManaComponentAccessor acc = (SharedManaComponentAccessor) tracker;
        Map<UUID, Integer> mine = acc.covenshexpatcher$subscribers().computeIfAbsent(player.getUUID(), k -> new HashMap<>());
        int seen = 0;
        for (UUID id : subscriptions()) {
            if (++seen > TricksterGuard.MAX_SUBSCRIPTIONS_PER_PACKET) break;
            if (!mine.containsKey(id)) {
                if (mine.size() >= TricksterGuard.MAX_SUBSCRIPTIONS_PER_PLAYER) break;
                if (!acc.covenshexpatcher$pools().containsKey(id) && !Files.exists(server.getWorldPath(LevelResource.ROOT)
                        .resolve("data").resolve("trickster").resolve("shared_mana_pool").resolve(id + ".dat"))) continue;
            }
            mine.put(id, 200);
        }
        tracker.syncTo(player);
    }
}
