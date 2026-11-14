package fun.justs.mixin.golemoverhaul;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import tech.alexnijjar.golemoverhaul.common.entities.golems.BarrelGolem;

@Mixin(BarrelGolem.class)
public abstract class BarrelGolemMixin {
    @ModifyArg(method = "pickUpItem",
            at = @At(value = "INVOKE", target = "Ltech/alexnijjar/golemoverhaul/common/entities/golems/BarrelGolem;equipItemIfPossible(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack covenshexpatcher$pickUpOne(ItemStack stack) {
        return stack.copyWithCount(1);
    }

    @ModifyArg(method = "mobInteract", index = 1,
            at = @At(value = "INVOKE", target = "Ltech/alexnijjar/golemoverhaul/common/entities/golems/BarrelGolem;setItemInHand(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V"))
    private ItemStack covenshexpatcher$takeOne(ItemStack stack) {
        return stack.copyWithCount(1);
    }
}
