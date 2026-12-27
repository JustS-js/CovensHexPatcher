package fun.justs.mixin.scriptorledger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fun.justs.scriptorledger.Audit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Level.class)
public abstract class LevelMixin {
    @WrapMethod(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z")
    private boolean scriptorledger$block(BlockPos pos, BlockState state, int flags, int depth, Operation<Boolean> original) {
        Audit.Scope scope = Audit.current();
        if (scope == null || !((Object) this instanceof ServerLevel level) || !level.getServer().isSameThread()) {
            return original.call(pos, state, flags, depth);
        }
        BlockPos stable = pos.immutable();
        try { scope.before(level, stable); } catch (RuntimeException e) { Audit.error(e); }
        try { return original.call(pos, state, flags, depth); }
        finally { try { scope.after(level, stable); } catch (RuntimeException e) { Audit.error(e); } }
    }
}
