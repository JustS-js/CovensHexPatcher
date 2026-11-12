package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.enchanted.BedTaglockSavedData;
import net.favouriteless.enchanted.common.items.EmptyTaglockItem;
import net.favouriteless.enchanted.common.items.component.EntityRefData;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EmptyTaglockItem.class)
public abstract class EmptyTaglockItemMixin {
    @Inject(method = "fillTaglock", remap = false, at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$noData(Player player, ItemStack stack, EntityRefData data, CallbackInfo ci) {
        if (data == null) ci.cancel();
    }

    @Inject(method = "useOn", at = @At(value = "INVOKE", shift = At.Shift.AFTER, remap = false,
            target = "Lnet/favouriteless/enchanted/common/enchanted/BedTaglockSavedData$BedTaglockData;setData(Lnet/favouriteless/enchanted/common/items/component/EntityRefData;)V"))
    private void covenshexpatcher$bedUsed(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        BedTaglockSavedData.get(context.getLevel()).setDirty();
    }
}
