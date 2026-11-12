package fun.justs.mixin.enchanted;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.favouriteless.enchanted.common.entities.VoodooItemEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VoodooItemEntity.class)
public abstract class VoodooItemEntityMixin {
    @ModifyExpressionValue(method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/favouriteless/enchanted/common/entities/VoodooItemEntity;getOwner()Lnet/minecraft/world/entity/Entity;"))
    private Entity covenshexpatcher$playersOnly(Entity owner) {
        return owner instanceof ServerPlayer ? owner : null;
    }
}
