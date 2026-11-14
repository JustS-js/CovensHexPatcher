package fun.justs.mixin.elixirum;

import dev.obscuria.elixirum.common.alchemy.ElixirumProfile;
import dev.obscuria.elixirum.common.alchemy.elixir.ElixirHolder;
import fun.justs.elixirum.ElixirumGuard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ElixirumProfile.class)
public abstract class ElixirumProfileMixin {
    @Shadow(remap = false) @Final protected List<ElixirHolder> collection;

    @Inject(method = {"unpack", "unpackCollection"}, at = @At("TAIL"), remap = false)
    private void covenshexpatcher$sanitize(ElixirumProfile.Packed packed, CallbackInfo ci) {
        ElixirumGuard.sanitize(this.collection);
    }
}
