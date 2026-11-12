package fun.justs.mixin.trickster;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import fun.justs.trickster.TrickScope;
import fun.justs.trickster.TricksterLedger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"))
    private void covenshexpatcher$before(BlockPos pos, BlockState state, int flags, int recursion, CallbackInfoReturnable<Boolean> cir,
                                         @Share("counted") LocalBooleanRef counted, @Share("track") LocalBooleanRef track,
                                         @Share("old") LocalRef<BlockState> old, @Share("be") LocalRef<BlockEntity> be) {
        if (!TrickScope.active()) return;
        Level self = (Level) (Object) this;
        TrickScope scope = TrickScope.current();
        if (scope.level != self) return;
        counted.set(true);
        if (++TrickScope.setBlockDepth != 1) return;
        track.set(true);
        old.set(self.getBlockState(pos));
        // a levitated block entity is removed before setBlock, and getBlockEntity would create a fresh empty one
        BlockEntity remembered = scope.removedBlockEntities.remove(pos);
        be.set(remembered != null ? remembered : self.getBlockEntity(pos));
    }

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("RETURN"))
    private void covenshexpatcher$after(BlockPos pos, BlockState state, int flags, int recursion, CallbackInfoReturnable<Boolean> cir,
                                        @Share("counted") LocalBooleanRef counted, @Share("track") LocalBooleanRef track,
                                        @Share("old") LocalRef<BlockState> old, @Share("be") LocalRef<BlockEntity> be) {
        if (!counted.get()) return;
        TrickScope.setBlockDepth--;
        if (!track.get() || !cir.getReturnValueZ()) return;
        TrickScope scope = TrickScope.current();
        if (scope == null) return;
        BlockState now = ((Level) (Object) this).getBlockState(pos);
        if (now != old.get()) {
            try {
                TricksterLedger.blockChanged(scope, pos, old.get(), be.get(), now);
            } catch (Throwable e) {
                fun.justs.trickster.TricksterGuard.LOG.warn("Ledger logging of a trick block change failed: {}", e.toString());
            }
        }
    }
}
