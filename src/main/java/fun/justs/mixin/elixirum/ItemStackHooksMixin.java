package fun.justs.mixin.elixirum;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.obscuria.elixirum.common.hooks.ItemStackHooks;
import fun.justs.elixirum.AlchemistEyePendant;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Alchemy properties are also shown while the Alchemist Eye is worn as a pendant. */
@Mixin(value = ItemStackHooks.class, remap = false)
public abstract class ItemStackHooksMixin {
    @ModifyExpressionValue(method = "getTooltipLines", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z", remap = true))
    private static boolean covenshexpatcher$pendant(boolean onHead, @Local(argsOnly = true) Player player) {
        return onHead || AlchemistEyePendant.isWorn(player);
    }
}
