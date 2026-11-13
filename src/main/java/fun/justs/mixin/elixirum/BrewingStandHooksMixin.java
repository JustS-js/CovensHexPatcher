package fun.justs.mixin.elixirum;

import dev.obscuria.elixirum.common.hooks.BrewingStandHooks;
import fun.justs.potionsauce.SauceCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(value = BrewingStandHooks.class, remap = false)
public abstract class BrewingStandHooksMixin {
    @Inject(method = "mayPlacePotion", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$food(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (SauceCompat.isSauceableFood(stack)) cir.setReturnValue(true);
    }

    @Inject(method = "mayPlaceIngredient", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$potion(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (SauceCompat.isSaucePotion(stack)) cir.setReturnValue(true);
    }

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$hopper(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot >= 0 && slot < 3 && SauceCompat.isSauceableFood(stack)) cir.setReturnValue(true);
        else if (slot == 3 && SauceCompat.isSaucePotion(stack)) cir.setReturnValue(true);
    }

    @Inject(method = "isBrewable", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$brewable(NonNullList<ItemStack> items, CallbackInfoReturnable<Boolean> cir) {
        if (SauceCompat.isSaucePotion(items.get(3))) cir.setReturnValue(SauceCompat.isBrewable(items));
    }

    @Inject(method = "doBrew", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$brew(Level level, BlockPos pos, NonNullList<ItemStack> items, CallbackInfo ci) {
        if (SauceCompat.isSaucePotion(items.get(3))) {
            SauceCompat.doBrew(level, pos, items);
            ci.cancel();
        }
    }
}
