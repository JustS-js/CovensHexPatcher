package fun.justs.mixin.scriptor;

import com.ssblur.scriptor.blockentity.ChalkBlockEntity;
import com.ssblur.scriptor.word.Spell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;


@Mixin(value = ChalkBlockEntity.class, remap = false)
public class ChalkBlockEntityMixin {
    private static final int COVENSHEXPATCHER$MAX_CHAIN = 128;

    @Inject(method = "cast()V", at = @At("HEAD"), cancellable = true)
    private void covenshexpatcher$limitChain(CallbackInfo ci) {
        ChalkBlockEntity self = (ChalkBlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null) return;

        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(self.getBlockPos());
        queue.add(self.getBlockPos());
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = pos.relative(direction);
                if (seen.contains(next) || !level.hasChunkAt(next)) continue;
                if (!(level.getBlockEntity(next) instanceof ChalkBlockEntity)) continue;
                seen.add(next);
                queue.add(next);
                if (seen.size() > COVENSHEXPATCHER$MAX_CHAIN) {
                    if (level instanceof ServerLevel server) Spell.Companion.fizzle(server, self.getBlockPos());
                    ci.cancel();
                    return;
                }
            }
        }
    }
}
