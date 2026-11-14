package fun.justs.mixin.accessories;

import fun.justs.accessories.AccessoriesGuard;
import io.wispforest.accessories.networking.server.ScreenOpen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenOpen.class)
public abstract class ScreenOpenMixin {
    @Inject(method = "handlePacket", at = @At("HEAD"), cancellable = true, remap = false)
    private static void covenshexpatcher$checkTarget(ScreenOpen packet, Player player, CallbackInfo ci) {
        if (packet.entityId() == -1 || player.level().isClientSide()) return;
        Entity entity = player.level().getEntity(packet.entityId());
        if (entity instanceof LivingEntity living && !AccessoriesGuard.mayTarget(player, living)) {
            ci.cancel();
        }
    }
}
