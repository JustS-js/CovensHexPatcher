package fun.justs.mixin.trickster;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.enjarai.trickster.block.ModularSpellConstructBlockEntity;
import dev.enjarai.trickster.spell.Fragment;
import dev.enjarai.trickster.spell.SpellExecutor;
import dev.enjarai.trickster.spell.execution.TickData;
import dev.enjarai.trickster.spell.execution.source.SpellSource;
import fun.justs.trickster.TricksterGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(ModularSpellConstructBlockEntity.class)
public abstract class ModularSpellConstructBlockEntityMixin {
    @WrapOperation(method = "lambda$tick$1", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Ldev/enjarai/trickster/spell/SpellExecutor;run(Ldev/enjarai/trickster/spell/execution/source/SpellSource;Ldev/enjarai/trickster/spell/execution/TickData;)Ljava/util/Optional;"))
    private Optional<Fragment> covenshexpatcher$budget(SpellExecutor executor, SpellSource source, TickData data, Operation<Optional<Fragment>> original) {
        BlockEntity self = (BlockEntity) (Object) this;
        if (!(self.getLevel() instanceof ServerLevel level)) return original.call(executor, source, data);
        BlockPos pos = self.getBlockPos();
        int left = TricksterGuard.budgetLeft(level, pos);
        if (left <= 0) return Optional.empty();
        if (data.getExecutionLimit() > left) data.withExecutionLimit(left);
        try {
            return original.call(executor, source, data);
        } finally {
            TricksterGuard.budgetUse(level, pos, data.getExecutions());
        }
    }
}
