package fun.justs.mixin.trickster;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.enjarai.trickster.entity.LevitatingBlockEntity;
import fun.justs.trickster.TrickScope;
import fun.justs.trickster.TricksterGuard;
import fun.justs.trickster.TricksterLedger;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevitatingBlockEntity.class)
public abstract class LevitatingBlockEntityMixin {
    @Unique private CompoundTag covenshexpatcher$data = new CompoundTag();

    @Inject(method = "setBlockEntityData", remap = false, at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$store(CompoundTag tag, CallbackInfo ci) {
        covenshexpatcher$data = tag == null ? new CompoundTag() : tag;
        ci.cancel();
    }

    @Inject(method = "getBlockEntityData", remap = false, at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$load(CallbackInfoReturnable<CompoundTag> cir) {
        cir.setReturnValue(covenshexpatcher$data);
    }

    @Inject(method = "spawnFromBlock", remap = false, at = @At("HEAD"))
    private static void covenshexpatcher$remember(Level level, BlockPos pos, BlockState state, float weight, Entity owner,
                                                 CallbackInfoReturnable<LevitatingBlockEntity> cir) {
        TrickScope scope = TrickScope.current();
        if (scope == null) return;
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null) scope.removedBlockEntities.put(pos.immutable(), be);
    }

    @Unique private BlockPos covenshexpatcher$landedAt;
    @Unique private BlockState covenshexpatcher$landedState;

    @WrapOperation(method = "trySolidify", remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean covenshexpatcher$landed(Level level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
        boolean placed = original.call(level, pos, state, flags);
        if (placed) {
            covenshexpatcher$landedAt = pos.immutable();
            covenshexpatcher$landedState = state;
        }
        return placed;
    }

    @Inject(method = "trySolidify", remap = false, at = @At("TAIL"))
    private void covenshexpatcher$logLanding(CallbackInfo ci) {
        BlockPos pos = covenshexpatcher$landedAt;
        if (pos == null) return;
        covenshexpatcher$landedAt = null;
        Level level = ((Entity) (Object) this).level();
        if (TricksterGuard.LEDGER && level instanceof ServerLevel serverLevel) {
            Entity owner = ((LevitatingBlockEntity) (Object) this).getOwner();
            TricksterLedger.levitatingPlaced(serverLevel, pos, covenshexpatcher$landedState, owner instanceof ServerPlayer p ? p : null);
        }
    }
}
