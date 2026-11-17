package fun.justs.mixin.ndu;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.scouter.netherdepthsupgrade.items.LavaFishingRodItem;
import dev.enjarai.trickster.spell.ItemTriggerHelper;
import dev.enjarai.trickster.spell.fragment.EntityFragment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(LavaFishingRodItem.class)
public abstract class LavaFishingRodItemMixin {
    @WrapOperation(method = "use", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean covenshexpatcher$triggerCast(Level level, Entity entity, Operation<Boolean> original,
                                                 @Local(argsOnly = true, name = "pPlayer") Player pPlayer,
                                                 @Local(name = "itemstack") ItemStack itemstack) {
        boolean result = original.call(level, entity);
        if (pPlayer instanceof ServerPlayer serverPlayer) {
            ItemTriggerHelper.trigger(serverPlayer, itemstack, List.of(EntityFragment.from(entity)));
        }
        return result;
    }
}
