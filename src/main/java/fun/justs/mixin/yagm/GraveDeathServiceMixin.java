package fun.justs.mixin.yagm;

import fun.justs.yagm.YagmGuard;
import it.hurts.sskirillss.yagm.event.death.service.GraveDeathService;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(GraveDeathService.class)
public abstract class GraveDeathServiceMixin {
    @Inject(method = "handle(Lnet/minecraft/server/level/ServerPlayer;Ljava/util/Collection;Lnet/minecraft/nbt/CompoundTag;)Z",
            at = @At("RETURN"), remap = false)
    private static void covenshexpatcher$restoreKept(ServerPlayer player, Collection<ItemEntity> drops, CompoundTag inventory,
                                                    CallbackInfoReturnable<Boolean> cir) {
        YagmGuard.afterDeath(player);
    }
}
