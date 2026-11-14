package fun.justs.mixin.animalgarden;

import aquariusplayz.animalgarden.commonraven.mob.ModMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "aquariusplayz.animalgarden.commonraven.mob.goals.ModItemGoal")
public abstract class RavenItemGoalMixin {
    @Shadow(remap = false) @Final protected ModMob mob;


    @Inject(method = "checkAndPerformAttack(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void covenshexpatcher$onlyLiveItem(Entity target, CallbackInfo ci) {
        ItemEntity item = this.mob.nearestItemEntity;
        if (item == null || !item.isAlive() || item.getItem().isEmpty()) {
            this.mob.nearestItemEntity = null;
            ci.cancel();
        }
    }
}
