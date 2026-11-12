package fun.justs.mixin.enchanted;

import net.favouriteless.enchanted.common.enchanted.poppet.PoppetEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PoppetEvents.class, remap = false)
public abstract class PoppetEventsMixin {
    @Inject(method = "onPlayerItemBreak", at = @At("HEAD"), cancellable = true)
    private static void covenshexpatcher$onlyWhenBroken(Player player, ItemStack item, InteractionHand hand, CallbackInfo ci) {
        if (hand == null || !player.getItemInHand(hand).isEmpty()) ci.cancel();
    }
}
