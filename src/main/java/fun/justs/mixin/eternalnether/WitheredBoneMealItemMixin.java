package fun.justs.mixin.eternalnether;

import fuzs.eternalnether.world.item.WitheredBoneMealItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WitheredBoneMealItem.class)
public abstract class WitheredBoneMealItemMixin {
    @Redirect(method = "growCrop", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/BoneMealItem;growCrop(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean covenshexpatcher$cropOnCopy(ItemStack stack, Level level, BlockPos pos) {
        return BoneMealItem.growCrop(stack.copy(), level, pos);
    }

    @Redirect(method = "growWaterPlant", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/BoneMealItem;growWaterPlant(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"))
    private static boolean covenshexpatcher$waterOnCopy(ItemStack stack, Level level, BlockPos pos, Direction dir) {
        return BoneMealItem.growWaterPlant(stack.copy(), level, pos, dir);
    }

    @Inject(method = "growCrop", at = @At("RETURN"))
    private static void covenshexpatcher$payOnceCrop(ItemStack stack, Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && !level.isClientSide) stack.shrink(1);
    }

    @Inject(method = "growWaterPlant", at = @At("RETURN"))
    private static void covenshexpatcher$payOnceWater(ItemStack stack, Level level, BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && !level.isClientSide) stack.shrink(1);
    }
}
