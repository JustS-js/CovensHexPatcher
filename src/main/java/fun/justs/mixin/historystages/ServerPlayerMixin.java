package fun.justs.mixin.historystages;

import net.bananemdnsa.historystages.platform.bus.EventBus;
import net.bananemdnsa.historystages.platform.event.entity.EntityTravelToDimensionEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {

    @Inject(method = "changeDimension", at = @At("HEAD"), cancellable = true)
    private void justsmppatcher$fixHistoryStagesDimensionLock(DimensionTransition dimensionTransition, CallbackInfoReturnable<Entity> cir) {
        EntityTravelToDimensionEvent event = EventBus.post(
                new EntityTravelToDimensionEvent(
                        (ServerPlayer) (Object) this, dimensionTransition.newLevel().dimension()
                )
        );
        if (event.isCanceled()) {
            cir.setReturnValue(null);
        }
    }
}
