package fun.justs.mixin.trickster;

import dev.enjarai.trickster.spell.fragment.storage.StorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(StorageSource.Merged.class)
public abstract class StorageSourceMergedMixin {
    @Inject(method = "<init>", remap = false, at = @At("RETURN"))
    private void covenshexpatcher$reject(List<StorageSource> sources, CallbackInfo ci) {
        throw new IllegalArgumentException("Merged storage sources are not supported");
    }
}
