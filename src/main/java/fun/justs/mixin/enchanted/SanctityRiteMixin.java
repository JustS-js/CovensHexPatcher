package fun.justs.mixin.enchanted;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.favouriteless.enchanted.common.enchanted.circle_magic.rites.SanctityRite;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SanctityRite.class)
public abstract class SanctityRiteMixin {
    @WrapOperation(method = "onTick", remap = false, require = 2,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void covenshexpatcher$finiteOnly(Entity entity, Vec3 delta, Operation<Void> original) {
        if (Double.isFinite(delta.x) && Double.isFinite(delta.y) && Double.isFinite(delta.z)) original.call(entity, delta);
    }
}
