package fun.justs.mixin.partytrick;

import com.ashaxolotl.partytrick.spell.trick.entity.decorative.MoveDecorativeEntityTrick;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.fragment.EntityFragment;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;

/**
 * Р9: the cost used the distance from the entity to the offset vector, but the move is relative,
 * so a long move could cost almost nothing. The per-tick running total was also never stored.
 */
@Mixin(MoveDecorativeEntityTrick.class)
public abstract class MoveDecorativeEntityTrickMixin {
    @WrapOperation(method = "move", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/phys/Vec3;distanceTo(Lnet/minecraft/world/phys/Vec3;)D"))
    private double covenshexpatcher$offsetLength(Vec3 entityPos, Vec3 offset, Operation<Double> original) {
        return offset.length();
    }

    @WrapOperation(method = "move", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Ldev/enjarai/trickster/spell/SpellContext;useScaledMana(D)V"))
    private void covenshexpatcher$runningTotal(SpellContext ctx, double cost, Operation<Void> original,
                                               @Local HashMap<EntityFragment, Float> moved, @Local(argsOnly = true) EntityFragment entity) {
        original.call(ctx, cost);
        moved.put(entity, (float) Math.sqrt(cost * 2));
    }
}
