package fun.justs.mixin.scriptor;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.ssblur.scriptor.helpers.targetable.Targetable;
import com.ssblur.scriptor.word.Spell;
import fun.justs.scriptor.ScriptorGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;


@Mixin(value = Spell.class, remap = false)
public class SpellMixin {
    @WrapMethod(method = "castOnTargets")
    private void covenshexpatcher$catchErrors(Targetable caster, List<Targetable> targets, boolean hooks, Operation<Void> original) {
        try {
            original.call(caster, targets, hooks);
        } catch (RuntimeException e) {
            ScriptorGuard.LOG.warn("Spell disrupted due to an error: {}", e.toString());
        }
    }

    @ModifyReturnValue(method = "cost", at = @At("RETURN"))
    private double covenshexpatcher$costFloor(double cost) {
        return Math.max(MIN_COST, cost);
    }

    private static final double MIN_COST = 1.0;
}
