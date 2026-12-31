package fun.justs.mixin.minecraft;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Datapacks use advancements as event triggers and grant them every second. Vanilla gives 0 experience for each one,
 * and that alone sends the experience to the client again. The locator bar hides for five seconds after every such
 * update, so it never showed up.
 */
@Mixin(AdvancementRewards.class)
public class AdvancementRewardsMixin {
    @WrapWithCondition(method = "grant", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;giveExperiencePoints(I)V"))
    private boolean covenshexpatcher$skipZeroExperience(ServerPlayer player, int experience) {
        return experience != 0;
    }
}
