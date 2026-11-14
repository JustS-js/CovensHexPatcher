package fun.justs.mixin.enchantingoverhauled;

import com.llamalad7.mixinextras.sugar.Local;
import johnsmith.enchantingoverhauled.menu.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {
    @ModifyArg(method = "lambda$upgradeEnchantment$6", remap = false,
            at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private int covenshexpatcher$chargeCost(int buttonIndex, @Local(name = "experienceLevelCost") int cost) {
        return cost;
    }
}
