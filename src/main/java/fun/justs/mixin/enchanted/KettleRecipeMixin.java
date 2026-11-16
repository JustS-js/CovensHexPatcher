package fun.justs.mixin.enchanted;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.favouriteless.enchanted.common.recipes.KettleRecipe;
import net.favouriteless.enchanted.common.util.ItemUtils;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = KettleRecipe.class, remap = false)
public abstract class KettleRecipeMixin {
    @WrapOperation(method = "itemsMatch", at = @At(value = "INVOKE",
            target = "Lnet/favouriteless/enchanted/common/util/ItemUtils;isSameItemPartial(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean covenshexpatcher$thrownFirst(ItemStack recipe, ItemStack thrown, Operation<Boolean> original) {
        return original.call(thrown, recipe);
    }
}
