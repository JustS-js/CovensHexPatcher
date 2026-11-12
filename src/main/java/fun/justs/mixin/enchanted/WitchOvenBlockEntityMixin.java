package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.blocks.entity.WitchOvenBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WitchOvenBlockEntity.class)
public abstract class WitchOvenBlockEntityMixin {
    private static final int[] COVENSHEXPATCHER$BOTTOM = new int[]{3, 4, 2};

    @Inject(method = "getSlotsForFace", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$bottomSlots(Direction face, CallbackInfoReturnable<int[]> cir) {
        if (face == Direction.DOWN) cir.setReturnValue(COVENSHEXPATCHER$BOTTOM);
    }

    @Inject(method = "canTakeItemThroughFace", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$fuelSlot(int index, ItemStack stack, Direction face, CallbackInfoReturnable<Boolean> cir) {
        if (face == Direction.DOWN && index == 2) cir.setReturnValue(stack.is(Items.WATER_BUCKET) || stack.is(Items.BUCKET));
    }
}
