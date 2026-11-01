package fun.justs.mixin.losttrinkets;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import guivnf.losttrinkets.item.trinkets.ThaGhostTrinket;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ThaGhostTrinket.class)
public abstract class ThaGhostTrinketMixin {

    @WrapOperation(method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private boolean justsmp$noSelfInvisibility(Player player, MobEffectInstance effect, Operation<Boolean> original) {
        return false;
    }
}
