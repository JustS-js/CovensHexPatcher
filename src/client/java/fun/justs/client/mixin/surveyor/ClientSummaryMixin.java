package fun.justs.client.mixin.surveyor;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import folk.sisby.surveyor.PlayerSummary;
import folk.sisby.surveyor.client.ClientSummary;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mixin(ClientSummary.class)
public abstract class ClientSummaryMixin {

    @ModifyReturnValue(method = "players", at = @At("RETURN"), remap = false)
    private Map<UUID, PlayerSummary> covenshexpatcher$nearbyPlayers(Map<UUID, PlayerSummary> players, Set<UUID> group) {
        var level = Minecraft.getInstance().level;
        if (level == null) return players;
        for (AbstractClientPlayer p : level.players()) {
            if (p.isSpectator() || p.isInvisible()) continue;
            players.putIfAbsent(p.getUUID(), new PlayerSummary.PlayerEntitySummary(p));
        }
        return players;
    }
}
