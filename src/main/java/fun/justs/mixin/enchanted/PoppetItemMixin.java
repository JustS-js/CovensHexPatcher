package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.enchanted.poppet.PoppetHelper;
import net.favouriteless.enchanted.common.init.EItems;
import net.favouriteless.enchanted.common.items.component.EDataComponents;
import net.favouriteless.enchanted.common.items.poppets.PoppetItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PoppetItem.class)
public abstract class PoppetItemMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$emptyTaglock(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (hand != InteractionHand.MAIN_HAND) return;
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        if (!PoppetHelper.isBound(main) && off.is(EItems.TAGLOCK_FILLED.get()) && !off.has(EDataComponents.ENTITY_REF.get())) {
            cir.setReturnValue(InteractionResultHolder.pass(main));
        }
    }
}
