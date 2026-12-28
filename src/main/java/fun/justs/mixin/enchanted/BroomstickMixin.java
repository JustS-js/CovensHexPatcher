package fun.justs.mixin.enchanted;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.favouriteless.enchanted.common.entities.Broomstick;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Broomstick.class)
public abstract class BroomstickMixin {
    @WrapOperation(method = "hurt", at = @At(value = "INVOKE",
        target = "Lnet/favouriteless/enchanted/common/entities/Broomstick;spawnAtLocation(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"))
    private ItemEntity covenshexpatcher$transferName(Broomstick broom, ItemLike item,
                                                    Operation<ItemEntity> original) {
        ItemEntity dropped = original.call(broom, item);
        Component name = broom.getCustomName();
        if (dropped != null && name != null) {
            ItemStack stack = dropped.getItem().copy();
            stack.set(DataComponents.CUSTOM_NAME, name.copy());
            dropped.setItem(stack);
        }
        return dropped;
    }
}
