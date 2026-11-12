package fun.justs.mixin.trickster;

import dev.enjarai.trickster.spell.SpellContext;
import dev.enjarai.trickster.spell.fragment.storage.StorageSource;
import dev.enjarai.trickster.spell.fragment.storage.VariantType;
import fun.justs.trickster.TrickScope;
import fun.justs.trickster.TricksterGuard;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StorageSource.Block.class)
public abstract class StorageSourceBlockMixin {
    @Shadow(remap = false) public abstract BlockPos pos();

    @Inject(method = "getStorage", remap = false, at = @At("HEAD"))
    private <T> void covenshexpatcher$check(SpellContext ctx, VariantType<T> variant, CallbackInfoReturnable<Storage<T>> cir) {
        BlockPos pos = pos();
        TricksterGuard.checkContainer(ctx, pos);
        TrickScope scope = TrickScope.current();
        if (scope != null) scope.snapshot(pos);
    }
}
