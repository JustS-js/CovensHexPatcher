package fun.justs.mixin.accessories;

import fun.justs.accessories.AccessoriesGuard;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.slot.SlotType;
import io.wispforest.accessories.data.SlotTypeLoader;
import io.wispforest.accessories.networking.server.SyncCosmeticToggle;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SyncCosmeticToggle.class)
public abstract class SyncCosmeticToggleMixin {
    @Inject(method = "handlePacket", at = @At("HEAD"), cancellable = true, remap = false)
    private static void covenshexpatcher$checkSlot(SyncCosmeticToggle packet, Player player, CallbackInfo ci) {
        if (player.level().isClientSide()) return;
        LivingEntity target = player;
        if (packet.entityId() != null) {
            if (!(player.level().getEntity(packet.entityId()) instanceof LivingEntity living) || !AccessoriesGuard.mayTarget(player, living)) {
                ci.cancel();
                return;
            }
            target = living;
        }
        AccessoriesCapability capability = AccessoriesCapability.get(target);
        if (capability == null) return;
        SlotType slotType = SlotTypeLoader.getSlotType(player.level(), packet.slotName());
        if (slotType == null) return;
        AccessoriesContainer container = capability.getContainer(slotType);
        int index = packet.slotIndex();
        if (container == null || index < 0 || index >= container.renderOptions().size() || index >= container.getSize()) {
            ci.cancel();
        }
    }
}
