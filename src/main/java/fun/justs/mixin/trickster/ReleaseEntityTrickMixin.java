package fun.justs.mixin.trickster;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.enjarai.trickster.item.component.EntityStorageComponent;
import dev.enjarai.trickster.item.component.ModComponents;
import dev.enjarai.trickster.spell.trick.entity.ReleaseEntityTrick;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ReleaseEntityTrick.class)
public abstract class ReleaseEntityTrickMixin {
    @WrapOperation(method = "release", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean covenshexpatcher$keep(ServerLevel level, Entity entity, Operation<Boolean> original,
                                          @Local(ordinal = 0) ItemStack offhand, @Local EntityStorageComponent stored) {
        boolean spawned = original.call(level, entity);
        if (!spawned) offhand.set(ModComponents.ENTITY_STORAGE, stored);
        return spawned;
    }
}
