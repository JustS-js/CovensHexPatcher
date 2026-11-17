package fun.justs.mixin.ndu;

import com.scouter.netherdepthsupgrade.entity.entities.SoulSuckerEntity;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.scouter.netherdepthsupgrade.entity.entities.SoulSuckerEntity$FindSoulSandGoal")
public abstract class SoulSuckerFindSoulSandGoalMixin {
    @Shadow(remap = false) @Final private SoulSuckerEntity mob;

    @Inject(method = {"canUse", "canContinueToUse"}, at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$mobGriefing(CallbackInfoReturnable<Boolean> cir) {
        if (!this.mob.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) cir.setReturnValue(false);
    }
}
