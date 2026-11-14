package fun.justs.mixin.naturalist;

import com.crispytwig.naturalist.world.item.KnapsackItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(KnapsackItem.class)
public abstract class KnapsackItemMixin {
    @Inject(method = "interactLivingEntity", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$refuse(ItemStack stack, Player player, LivingEntity target, InteractionHand hand,
                                         CallbackInfoReturnable<InteractionResult> cir) {
        if (target.isVehicle()) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
        }
        if (target instanceof OwnableEntity ownable) {
            UUID owner = ownable.getOwnerUUID();
            if (owner != null && !owner.equals(player.getUUID())) {
                cir.setReturnValue(InteractionResult.PASS);
            }
        }
    }
}
