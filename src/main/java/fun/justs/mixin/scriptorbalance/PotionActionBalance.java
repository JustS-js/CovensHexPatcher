package fun.justs.mixin.scriptorbalance;

import com.ssblur.scriptor.word.action.potions.PotionAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = PotionAction.class, remap = false)
abstract class PotionActionBalance {
    @ModifyArg(
        method = "apply(Lcom/ssblur/scriptor/helpers/targetable/Targetable;Lcom/ssblur/scriptor/helpers/targetable/Targetable;[Lcom/ssblur/scriptor/api/word/Descriptor;Ljava/util/List;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;<init>(Lnet/minecraft/core/Holder;II)V", remap = true),
        index = 2,
        require = 1
    )
    private int capEffectAmplifier(int amplifier) {
        return Math.min(amplifier, 2);
    }
}
