package fun.justs.mixin.surveyor;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Multimap;
import com.google.common.collect.Table;
import folk.sisby.surveyor.Surveyor;
import folk.sisby.surveyor.landmark.Landmark;
import folk.sisby.surveyor.landmark.WorldLandmarks;
import folk.sisby.surveyor.packet.SyncLandmarksAddedPacket;
import folk.sisby.surveyor.packet.SyncLandmarksRemovedPacket;
import fun.justs.surveyor.SurveyorGuard;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.UUID;

@Mixin(WorldLandmarks.class)
public abstract class WorldLandmarksMixin {
    @Shadow(remap = false) public abstract Multimap<UUID, ResourceLocation> keySet(folk.sisby.surveyor.SurveyorExploration exploration);

    @Inject(method = "readUpdatePacket(Lfolk/sisby/surveyor/packet/SyncLandmarksAddedPacket;Lnet/minecraft/server/level/ServerPlayer;)Lcom/google/common/collect/Table;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void covenshexpatcher$limitAdded(SyncLandmarksAddedPacket packet, ServerPlayer sender,
                                            CallbackInfoReturnable<Table<UUID, ResourceLocation, Landmark>> cir) {
        if (sender == null) return; // server-made landmarks (deaths, portals) and the client side
        if (!SurveyorGuard.allowPacket(sender)) {
            SurveyorGuard.refuse(sender, "too many landmark packets");
            cir.setReturnValue(HashBasedTable.create());
            return;
        }
        UUID uuid = Surveyor.getUuid(sender);
        Collection<ResourceLocation> owned = this.keySet(null).get(uuid);
        long added = packet.landmarks().row(uuid).keySet().stream().filter(id -> !owned.contains(id)).count();
        if (owned.size() + added > SurveyorGuard.MAX_WAYPOINTS_PER_DIMENSION) {
            SurveyorGuard.refuse(sender, "waypoint limit " + SurveyorGuard.MAX_WAYPOINTS_PER_DIMENSION + " (has " + owned.size() + ", adds " + added + ")");
            cir.setReturnValue(HashBasedTable.create());
        }
    }

    @Inject(method = "readUpdatePacket(Lfolk/sisby/surveyor/packet/SyncLandmarksRemovedPacket;Lnet/minecraft/server/level/ServerPlayer;)Lcom/google/common/collect/Table;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void covenshexpatcher$limitRemoved(SyncLandmarksRemovedPacket packet, ServerPlayer sender,
                                              CallbackInfoReturnable<Table<UUID, ResourceLocation, Landmark>> cir) {
        if (sender != null && !SurveyorGuard.allowPacket(sender)) {
            SurveyorGuard.refuse(sender, "too many landmark packets");
            cir.setReturnValue(HashBasedTable.create());
        }
    }
}
