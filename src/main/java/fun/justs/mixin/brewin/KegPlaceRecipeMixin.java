package fun.justs.mixin.brewin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fun.justs.brewin.BrewinGuard;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import umpaz.brewinandchewin.common.block.entity.KegBlockEntity;
import umpaz.brewinandchewin.common.block.entity.container.KegPlaceRecipe;

import java.util.List;

@Mixin(KegPlaceRecipe.class)
public abstract class KegPlaceRecipeMixin {
    @WrapOperation(method = "handleRecipeClicked", remap = false,
            at = @At(value = "INVOKE", ordinal = 0, remap = true, target = "Lumpaz/brewinandchewin/common/block/entity/KegBlockEntity;extractInGui(Lnet/minecraft/world/item/ItemStack;I)Ljava/util/List;"))
    private List<ItemStack> covenshexpatcher$takeOutFirst(KegBlockEntity keg, ItemStack live, int max, Operation<List<ItemStack>> original) {
        ItemStack taken = live.copy();
        live.setCount(0);
        return BrewinGuard.orGiveBack(original.call(keg, taken, max), taken);
    }

    @WrapOperation(method = "handleRecipeClicked", remap = false,
            at = {@At(value = "INVOKE", ordinal = 1, remap = true, target = "Lumpaz/brewinandchewin/common/block/entity/KegBlockEntity;extractInGui(Lnet/minecraft/world/item/ItemStack;I)Ljava/util/List;"),
                  @At(value = "INVOKE", ordinal = 2, remap = true, target = "Lumpaz/brewinandchewin/common/block/entity/KegBlockEntity;extractInGui(Lnet/minecraft/world/item/ItemStack;I)Ljava/util/List;")})
    private List<ItemStack> covenshexpatcher$giveBack(KegBlockEntity keg, ItemStack taken, int max, Operation<List<ItemStack>> original) {
        return BrewinGuard.orGiveBack(original.call(keg, taken, max), taken);
    }
}
