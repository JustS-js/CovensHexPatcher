package fun.justs.mixin.potionsauce;

import fun.justs.potionsauce.SauceCompat;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingStandBlockEntityMixin {
    @Shadow private NonNullList<ItemStack> items;

    @Inject(method = "canPlaceItemThroughFace", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$oneFoodPerSlot(int index, ItemStack stack, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (index >= 0 && index < 3 && SauceCompat.isSauceableFood(stack) && !items.get(index).isEmpty()) {
            cir.setReturnValue(false);
        }
    }
}
