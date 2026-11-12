package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.blocks.entity.SpinningWheelBlockEntity;
import net.favouriteless.enchanted.common.recipes.SpinningRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpinningWheelBlockEntity.class)
public abstract class SpinningWheelBlockEntityMixin {
    @Shadow(remap = false) private int spinDuration;

    @Inject(method = "spin", remap = false, at = @At("TAIL"))
    private void covenshexpatcher$markChanged(RecipeHolder<SpinningRecipe> recipe, CallbackInfo ci) {
        ((BlockEntity) (Object) this).setChanged();
    }

    @ModifyConstant(method = "setItem", constant = @Constant(intValue = 4))
    private int covenshexpatcher$outputSlot(int original) {
        return 3;
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void covenshexpatcher$loadDuration(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (tag.getInt("spinDuration") > 0) spinDuration = tag.getInt("spinDuration");
    }
}
