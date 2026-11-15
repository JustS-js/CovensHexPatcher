package fun.justs.mixin.illagerinvasion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "fuzs.illagerinvasion.world.entity.monster.Firecaller$AreaDamageGoal")
public abstract class FirecallerAreaDamageMixin {
    @Redirect(method = "buff",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean covenshexpatcher$safeFire(Level level, BlockPos pos, BlockState fire) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return false;
        if (!BaseFireBlock.canBePlacedAt(level, pos, Direction.NORTH)) return false;
        return level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
    }
}
