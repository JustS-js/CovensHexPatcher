package fun.justs.mixin.enchanted;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.favouriteless.enchanted.common.util.ItemUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemUtils.class)
public abstract class ItemUtilsMixin {
    @WrapOperation(method = "giveOrDrop*", remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean covenshexpatcher$addItem(Level level, Entity player, Operation<Boolean> original, @Local ItemEntity item) {
        return original.call(level, item);
    }
}
